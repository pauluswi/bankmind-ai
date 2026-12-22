package com.bankmind.documents;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class DocumentApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void requiresAnAuthenticatedSessionForDocumentReads() throws Exception {
        mockMvc.perform(get("/api/v1/documents"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void filtersSeedDocumentsByRoleAndHidesUnauthorizedMetadata() throws Exception {
        String session = login("john.cs");

        mockMvc.perform(get("/api/v1/documents").header("X-Session-Id", session))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.documentId == 'DOC-001')]").exists())
            .andExpect(jsonPath("$[?(@.documentId == 'DOC-004')]").doesNotExist());

        mockMvc.perform(get("/api/v1/documents/DOC-002").header("X-Session-Id", session))
            .andExpect(status().isNotFound());
    }

    @Test
    void adminCanIngestAndActivateNewVersion() throws Exception {
        String session = login("admin");
        var metadata = new MockMultipartFile(
            "metadata", "metadata.json", MediaType.APPLICATION_JSON_VALUE,
            """
            {"documentName":"Demo Lending Policy","category":"LENDING","classification":"INTERNAL",
             "owner":"Credit","effectiveDate":"2025-01-01","allowedRoles":["ADMIN","CREDIT_OFFICER"],
             "version":"1.0"}
            """.getBytes(StandardCharsets.UTF_8)
        );
        var file = new MockMultipartFile(
            "file", "demo-policy.md", "text/markdown",
            "# Demo Policy\n\nApplications require verified identity and a documented repayment purpose."
                .getBytes(StandardCharsets.UTF_8)
        );
        MvcResult createdResult = mockMvc.perform(multipart("/api/v1/documents")
                .file(metadata).file(file).header("X-Session-Id", session))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.versions[0].status").value("DRAFT"))
            .andExpect(jsonPath("$.versions[0].processingStatus").value("COMPLETED"))
            .andExpect(jsonPath("$.versions[0].chunkCount").value(1))
            .andReturn();

        String documentId = field(createdResult, "documentId");

        mockMvc.perform(post("/api/v1/documents/{id}/activate", documentId)
                .header("X-Session-Id", session))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.versions[0].status").value("ACTIVE"));
    }

    @Test
    void onlyAdminCanUploadDocuments() throws Exception {
        String session = login("john.cs");
        String adminSession = login("admin");
        var metadata = new MockMultipartFile(
            "metadata", "metadata.json", MediaType.APPLICATION_JSON_VALUE,
            """
            {"documentName":"Nope","category":"KYC","classification":"INTERNAL","owner":"Ops",
             "effectiveDate":"2025-01-01","allowedRoles":["ADMIN"],"version":"1.0"}
            """.getBytes(StandardCharsets.UTF_8)
        );
        var file = new MockMultipartFile("file", "file.txt", "text/plain", "text".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/api/v1/documents")
                .file(metadata).file(file)
                .header("X-Session-Id", session)
                .header("X-Correlation-Id", session))
            .andExpect(status().isForbidden());

        MvcResult auditResult = mockMvc.perform(get("/api/v1/admin/audit")
                .header("X-Session-Id", adminSession))
            .andExpect(status().isOk())
            .andReturn();
        org.junit.jupiter.api.Assertions.assertTrue(
            auditResult.getResponse().getContentAsString().contains("ADMIN_DOCUMENTS")
        );
        org.junit.jupiter.api.Assertions.assertFalse(
            auditResult.getResponse().getContentAsString().contains(session)
        );
    }

    @Test
    void activatingNewVersionSupersedesThePreviouslyActiveVersion() throws Exception {
        String session = login("admin");
        var metadata = new MockMultipartFile(
            "metadata", "metadata.json", MediaType.APPLICATION_JSON_VALUE,
            """
            {"version":"2.3","effectiveDate":"2025-08-01"}
            """.getBytes(StandardCharsets.UTF_8)
        );
        var file = new MockMultipartFile(
            "file", "credit-policy.md", "text/markdown",
            "# Revised approval process\n\nReview current repayment capacity."
                .getBytes(StandardCharsets.UTF_8)
        );
        MvcResult uploadResult = mockMvc.perform(multipart("/api/v1/documents/DOC-004/versions")
                .file(metadata).file(file).header("X-Session-Id", session))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.versions[1].version").value("2.3"))
            .andExpect(jsonPath("$.versions[1].status").value("DRAFT"))
            .andReturn();

        String versionId = versionIdFor(uploadResult, "2.3");
        mockMvc.perform(post("/api/v1/documents/DOC-004/versions/{versionId}/activate", versionId)
                .header("X-Session-Id", session))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.versions[0].status").value("SUPERSEDED"))
            .andExpect(jsonPath("$.versions[1].status").value("ACTIVE"));
    }

    private String login(String username) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"demo123\"}"))
            .andExpect(status().isOk())
            .andReturn();
        return field(result, "sessionId");
    }

    private String field(MvcResult result, String name) throws Exception {
        String json = result.getResponse().getContentAsString();
        var matcher = java.util.regex.Pattern.compile("\"" + name + "\":\"([^\"]+)\"").matcher(json);
        if (!matcher.find()) {
            throw new AssertionError("Response did not contain " + name);
        }
        return matcher.group(1);
    }

    private String versionIdFor(MvcResult result, String version) throws Exception {
        String json = result.getResponse().getContentAsString();
        var matcher = java.util.regex.Pattern
            .compile("\"versionId\":\"([^\"]+)\",\"version\":\"" + version + "\"")
            .matcher(json);
        if (!matcher.find()) {
            throw new AssertionError("Response did not contain version " + version);
        }
        return matcher.group(1);
    }
}
