package com.antasena;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class RestApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void logsInWithDemoUserAndReturnsBearerToken() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"demo\",\"password\":\"Demo123!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isString())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(3600))
                .andExpect(jsonPath("$.username").value("demo"));
    }

    @Test
    void rejectsInvalidLogin() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"demo\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    void rejectsUnauthenticatedPatientAccess() throws Exception {
        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void returnsStateLookupForAuthenticatedUser() throws Exception {
        mockMvc.perform(get("/api/states")
                        .header("Authorization", "Bearer " + loginToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(8))
                .andExpect(jsonPath("$[0].code").isString());
    }

    @Test
    void validatesRequiredPatientFields() throws Exception {
        mockMvc.perform(post("/api/patients")
                        .header("Authorization", "Bearer " + loginToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isString());
    }

    @Test
    void rejectsInvalidDateOfBirthFormat() throws Exception {
        ObjectNode patient = patientRequest("Jane", "Smith", "NSW");
        patient.put("dateOfBirth", "12/04/1985");

        mockMvc.perform(post("/api/patients")
                        .header("Authorization", "Bearer " + loginToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patient)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("dateOfBirth must use date format yyyy-MM-dd"));
    }

    @Test
    void rejectsInvalidAustralianPhoneNumber() throws Exception {
        ObjectNode patient = patientRequest("Jane", "Smith", "NSW");
        patient.put("phoneNumber", "123");

        mockMvc.perform(post("/api/patients")
                        .header("Authorization", "Bearer " + loginToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patient)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("phoneNumber must be a valid Australian phone number"));
    }

    @Test
    void rejectsInvalidStateCode() throws Exception {
        ObjectNode patient = patientRequest("Jane", "Smith", "XX");

        mockMvc.perform(post("/api/patients")
                        .header("Authorization", "Bearer " + loginToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patient)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid state: XX"));
    }

    @Test
    void rejectsDuplicatePatientCreation() throws Exception {
        String token = loginToken();
        ObjectNode createRequest = patientRequest("Duplicate", "Case", "NSW");

        MvcResult createResult = mockMvc.perform(post("/api/patients")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();
        String pid = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("pid").asText();

        ObjectNode duplicateRequest = patientRequest("duplicate", "CASE", "NSW");
        mockMvc.perform(post("/api/patients")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "Active patient already exists with the same first name, last name, and date of birth"
                ));

        mockMvc.perform(delete("/api/patients/{pid}", pid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    @Test
    void createsSearchesUpdatesAndSoftDeletesPatient() throws Exception {
        String token = loginToken();
        ObjectNode createRequest = patientRequest("Jane", "Smith", "NSW");

        MvcResult createResult = mockMvc.perform(post("/api/patients")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pid").isString())
                .andExpect(jsonPath("$.version").value(0))
                .andReturn();

        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        String pid = created.get("pid").asText();
        assertThat(pid).matches("P\\d{6}");

        mockMvc.perform(get("/api/patients")
                        .param("search", pid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].pid").value(pid));

        ObjectNode updateRequest = patientRequest("Janet", "Smith", "VIC");
        updateRequest.put("version", created.get("version").asLong());

        mockMvc.perform(put("/api/patients/{pid}", pid)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Janet"))
                .andExpect(jsonPath("$.address.state").value("VIC"))
                .andExpect(jsonPath("$.version").value(1));

        mockMvc.perform(delete("/api/patients/{pid}", pid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/patients/{pid}", pid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    private String loginToken() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"demo\",\"password\":\"Demo123!\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
    }

    private ObjectNode patientRequest(String firstName, String lastName, String state) {
        ObjectNode address = objectMapper.createObjectNode()
                .put("addressLine", "12 Example Street")
                .put("suburb", "Sydney")
                .put("state", state)
                .put("postcode", "2000");
        ObjectNode patient = objectMapper.createObjectNode()
                .put("firstName", firstName)
                .put("lastName", lastName)
                .put("dateOfBirth", "1985-04-12")
                .put("gender", "FEMALE")
                .put("phoneNumber", "0412345678");
        patient.set("address", address);
        return patient;
    }
}
