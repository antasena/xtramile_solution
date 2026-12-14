package com.antasena.integration;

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

    @Test
    void defaultsPatientSortToPidAscending() throws Exception {
        mockMvc.perform(get("/api/patients")
                        .param("page", "0")
                        .param("size", "5")
                        .header("Authorization", "Bearer " + loginToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sort[0]").value("pid,asc"))
                .andExpect(jsonPath("$.content[0].pid").value("P000001"))
                .andExpect(jsonPath("$.content[1].pid").value("P000002"));
    }

    @Test
    void rejectsUnsupportedPatientSortProperty() throws Exception {
        mockMvc.perform(get("/api/patients")
                        .param("sort", "phoneNumber,asc")
                        .header("Authorization", "Bearer " + loginToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Unsupported sort property: phoneNumber. Supported properties: dateOfBirth, firstName, lastName, pid"
                ));
    }

    @Test
    void returnsConflictForStalePatientVersion() throws Exception {
        String token = loginToken();
        JsonNode created = createPatient(token, patientRequest("Lock", "Conflict", "NSW"));
        String pid = created.get("pid").asText();

        try {
            ObjectNode staleUpdate = patientRequest("Locked", "Conflict", "NSW");
            staleUpdate.put("version", created.get("version").asLong());

            mockMvc.perform(put("/api/patients/{pid}", pid)
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(staleUpdate)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.version").value(1));

            mockMvc.perform(put("/api/patients/{pid}", pid)
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(staleUpdate)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value(
                            "Patient has been modified by another transaction: " + pid
                    ));
        } finally {
            deletePatient(token, pid);
        }
    }

    @Test
    void exactPidSearchAppliesPaginationBeyondFirstPage() throws Exception {
        String token = loginToken();

        mockMvc.perform(get("/api/patients")
                        .param("search", "P000001")
                        .param("page", "0")
                        .param("size", "10")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].pid").value("P000001"));

        mockMvc.perform(get("/api/patients")
                        .param("search", "P000001")
                        .param("page", "1")
                        .param("size", "10")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    void paginatesAndSortsPatientSearchResults() throws Exception {
        String token = loginToken();
        ObjectNode alpha = patientRequest("Alpha", "QsortAlpha", "NSW");
        alpha.put("dateOfBirth", "1990-01-01");
        ObjectNode bravo = patientRequest("Bravo", "QsortAlpha", "NSW");
        bravo.put("dateOfBirth", "1980-01-01");
        ObjectNode charlie = patientRequest("Charlie", "QsortBravo", "NSW");
        charlie.put("dateOfBirth", "1970-01-01");

        JsonNode first = createPatient(token, alpha);
        JsonNode second = createPatient(token, bravo);
        JsonNode third = createPatient(token, charlie);

        try {
            mockMvc.perform(get("/api/patients")
                            .param("search", "qsort")
                            .param("page", "0")
                            .param("size", "2")
                            .param("sort", "lastName,asc", "firstName,asc")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalElements").value(3))
                    .andExpect(jsonPath("$.totalPages").value(2))
                    .andExpect(jsonPath("$.size").value(2))
                    .andExpect(jsonPath("$.content.length()").value(2))
                    .andExpect(jsonPath("$.content[0].firstName").value("Alpha"))
                    .andExpect(jsonPath("$.content[1].firstName").value("Bravo"))
                    .andExpect(jsonPath("$.sort[0]").value("lastName,asc"))
                    .andExpect(jsonPath("$.sort[1]").value("firstName,asc"));

            mockMvc.perform(get("/api/patients")
                            .param("search", "qsort")
                            .param("page", "1")
                            .param("size", "2")
                            .param("sort", "lastName,asc", "firstName,asc")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content.length()").value(1))
                    .andExpect(jsonPath("$.content[0].firstName").value("Charlie"));
        } finally {
            deletePatient(token, first.get("pid").asText());
            deletePatient(token, second.get("pid").asText());
            deletePatient(token, third.get("pid").asText());
        }
    }


    @Test
    void listsOnlyActivePatientNotesWithPagination() throws Exception {
        mockMvc.perform(get("/api/patients/{pid}/notes", "P000001")
                        .param("page", "0")
                        .param("size", "2")
                        .header("Authorization", "Bearer " + loginToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].recordStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.content[0].noteText").isString())
                .andExpect(jsonPath("$.sort[0]").value("createdAt,desc"));
    }

    @Test
    void createsAndUpdatesPatientNote() throws Exception {
        String token = loginToken();
        ObjectNode createRequest = objectMapper.createObjectNode()
                .put("noteText", "  Patient prefers morning contact.  ");

        MvcResult createResult = mockMvc.perform(post("/api/patients/{pid}/notes", "P000003")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.noteText").value("Patient prefers morning contact."))
                .andExpect(jsonPath("$.recordStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.version").value(0))
                .andReturn();

        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        String noteId = created.get("id").asText();
        ObjectNode updateRequest = objectMapper.createObjectNode()
                .put("noteText", "Updated contact preference.")
                .put("version", created.get("version").asLong());

        mockMvc.perform(put("/api/patients/{pid}/notes/{noteId}", "P000003", noteId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.noteText").value("Updated contact preference."))
                .andExpect(jsonPath("$.version").value(1));

        mockMvc.perform(put("/api/patients/{pid}/notes/{noteId}", "P000003", noteId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isConflict());
    }

    @Test
    void validatesPatientNoteRequests() throws Exception {
        String token = loginToken();

        mockMvc.perform(post("/api/patients/{pid}/notes", "P000001")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"noteText\":\"   \"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/patients/{pid}/notes", "P000001")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"noteText\":\"" + "x".repeat(1001) + "\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/patients/{pid}/notes", "P999999")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"noteText\":\"valid\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/patients/{pid}/notes", "P000001")
                        .param("sort", "noteText,asc")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Unsupported sort property: noteText. Supported properties: createdAt, updatedAt"
                ));
    }

    @Test
    void rejectsUnauthenticatedPatientNoteAccess() throws Exception {
        mockMvc.perform(get("/api/patients/{pid}/notes", "P000001"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsNoteUpdateWhenNoteBelongsToAnotherPatient() throws Exception {
        String token = loginToken();
        String seededNoteId = "00000000-0000-4000-a000-000000000001";
        ObjectNode updateRequest = objectMapper.createObjectNode()
                .put("noteText", "Wrong patient update")
                .put("version", 0);

        mockMvc.perform(put("/api/patients/{pid}/notes/{noteId}", "P000002", seededNoteId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isNotFound());
    }

    @Test
    void patientSearchIncludesActiveNoteCounts() throws Exception {
        mockMvc.perform(get("/api/patients")
                        .param("search", "P000001")
                        .header("Authorization", "Bearer " + loginToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].pid").value("P000001"))
                .andExpect(jsonPath("$.content[0].noteCount").value(3));
    }

    private String loginToken() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"demo\",\"password\":\"Demo123!\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
    }

    private JsonNode createPatient(String token, ObjectNode request) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/patients")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private void deletePatient(String token, String pid) throws Exception {
        mockMvc.perform(delete("/api/patients/{pid}", pid)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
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
