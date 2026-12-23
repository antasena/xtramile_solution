package com.antasena.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class ActuatorIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void healthEndpointIsPublicWithoutInternalDetails() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components").doesNotExist());
    }

    @Test
    void infoEndpointIsPublic() throws Exception {
        mockMvc.perform(get("/actuator/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.application.name").value("Patient Record System API"))
                .andExpect(jsonPath("$.application.description").isString())
                .andExpect(jsonPath("$.application.version").isString());
    }

    @Test
    void restrictedActuatorEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/actuator/metrics"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void regularUserCannotAccessRestrictedActuatorEndpoints() throws Exception {
        mockMvc.perform(get("/actuator/metrics")
                        .header("Authorization", "Bearer " + loginToken("demo", "Demo123!")))
                .andExpect(status().isForbidden());
    }

    @Test
    void regularUserDoesNotSeeHealthDetails() throws Exception {
        mockMvc.perform(get("/actuator/health")
                        .header("Authorization", "Bearer " + loginToken("demo", "Demo123!")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components").doesNotExist());
    }

    @Test
    void internalUserSeesDatabaseAndDiskHealthDetails() throws Exception {
        mockMvc.perform(get("/actuator/health")
                        .header("Authorization", "Bearer " + loginToken("internal", "Internal123!")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components.db.status").value("UP"))
                .andExpect(jsonPath("$.components.db.details.database").value("H2"))
                .andExpect(jsonPath("$.components.diskSpace.status").value("UP"))
                .andExpect(jsonPath("$.components.diskSpace.details.total").isNumber())
                .andExpect(jsonPath("$.components.diskSpace.details.free").isNumber())
                .andExpect(jsonPath("$.components.diskSpace.details.path").isString());
    }

    @Test
    void internalUserCanListMetricsAndInspectDiskUsage() throws Exception {
        String token = loginToken("internal", "Internal123!");

        MvcResult result = mockMvc.perform(get("/actuator/metrics")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode names = objectMapper.readTree(result.getResponse().getContentAsString()).get("names");
        assertThat(names.toString()).contains("disk.free", "disk.total", "hikaricp.connections.active");

        mockMvc.perform(get("/actuator/metrics/disk.free")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("disk.free"))
                .andExpect(jsonPath("$.measurements[0].value").isNumber());
    }

    @Test
    void internalUserCanInspectDatabaseConnectionUsage() throws Exception {
        String token = loginToken("internal", "Internal123!");

        mockMvc.perform(get("/actuator/metrics/hikaricp.connections.active")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("hikaricp.connections.active"))
                .andExpect(jsonPath("$.measurements[0].value").isNumber());

        mockMvc.perform(get("/actuator/metrics/hikaricp.connections.idle")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("hikaricp.connections.idle"))
                .andExpect(jsonPath("$.measurements[0].value").isNumber());
    }

    private String loginToken(String username, String password) throws Exception {
        String request = String.format(
                "{\"username\":\"%s\",\"password\":\"%s\"}",
                username,
                password
        );
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
    }
}
