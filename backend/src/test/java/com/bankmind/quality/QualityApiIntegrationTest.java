package com.bankmind.quality;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class QualityApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void evaluationIsAdminOnlyAndRunsTheFortyCaseDataset() throws Exception {
        String adminSession = login("admin");
        mockMvc.perform(get("/api/v1/admin/evaluation")
                .header("X-Session-Id", adminSession))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.evaluationMode").value("DETERMINISTIC_MOCK_HEURISTICS"))
            .andExpect(jsonPath("$.totalCases").value(40))
            .andExpect(jsonPath("$.casesByCategory.ANSWERABLE").value(20))
            .andExpect(jsonPath("$.casesByCategory.MULTI_DOCUMENT").value(5))
            .andExpect(jsonPath("$.casesByCategory.INSUFFICIENT_EVIDENCE").value(5))
            .andExpect(jsonPath("$.casesByCategory.ACCESS_CONTROL").value(5))
            .andExpect(jsonPath("$.casesByCategory.CITATION_VALIDATION").value(5))
            .andExpect(jsonPath("$.metrics.retrievalRecallAt5").value(1.0))
            .andExpect(jsonPath("$.metrics.evidenceSupportRate").value(1.0))
            .andExpect(jsonPath("$.metrics.answerRelevanceRate")
                .value(org.hamcrest.Matchers.greaterThanOrEqualTo(0.95)))
            .andExpect(jsonPath("$.metrics.citationAccuracy")
                .value(org.hamcrest.Matchers.greaterThanOrEqualTo(0.65)))
            .andExpect(jsonPath("$.metrics.abstentionAccuracy")
                .value(org.hamcrest.Matchers.greaterThanOrEqualTo(0.97)))
            .andExpect(jsonPath("$.metrics.accessControlPassRate").value(1.0))
            .andExpect(jsonPath("$.metrics.contextPrecisionAt5")
                .value(org.hamcrest.Matchers.greaterThanOrEqualTo(0.5)));

        mockMvc.perform(get("/api/v1/admin/evaluation"))
            .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/evaluation")
                .header("X-Session-Id", login("john.cs")))
            .andExpect(status().isForbidden());
    }

    @Test
    void feedbackMustBelongToAnAssistantMessageAndIsIncludedInAdminMetrics() throws Exception {
        String employeeSession = login("john.cs");
        MvcResult chat = mockMvc.perform(post("/api/v1/chat")
                .header("X-Session-Id", employeeSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"question":"How are payment instructions validated?"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.messageId").isNotEmpty())
            .andReturn();
        String conversationId = field(chat, "conversationId");
        String assistantMessageId = field(chat, "messageId");

        mockMvc.perform(post("/api/v1/feedback")
                .header("X-Session-Id", employeeSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"conversationId":"%s","messageId":"%s","category":"HELPFUL"}
                    """.formatted(conversationId, assistantMessageId)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.category").value("HELPFUL"));

        MvcResult history = mockMvc.perform(get("/api/v1/conversations/{id}", conversationId)
                .header("X-Session-Id", employeeSession))
            .andExpect(status().isOk())
            .andReturn();
        String userMessageId = field(history, "messageId");
        mockMvc.perform(post("/api/v1/feedback")
                .header("X-Session-Id", employeeSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"conversationId":"%s","messageId":"%s","category":"HELPFUL"}
                    """.formatted(conversationId, userMessageId)))
            .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/admin/metrics")
                .header("X-Session-Id", login("admin")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.feedbackCount").value(1))
            .andExpect(jsonPath("$.feedbackByCategory.HELPFUL").value(1))
            .andExpect(jsonPath("$.simulated").value(true));
        mockMvc.perform(get("/api/v1/admin/metrics")
                .header("X-Session-Id", employeeSession))
            .andExpect(status().isForbidden());
    }

    @Test
    void adminDashboardAndResetAreAvailableWithoutDocker() throws Exception {
        String adminSession = login("admin");

        mockMvc.perform(get("/api/v1/admin/dashboard")
                .header("X-Session-Id", adminSession))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.documentCount").value(11))
            .andExpect(jsonPath("$.activeDocumentCount").value(11))
            .andExpect(jsonPath("$.simulated").value(true))
            .andExpect(jsonPath("$.environment").value("DEMO"));

        mockMvc.perform(post("/api/v1/admin/demo/reset")
                .header("X-Session-Id", adminSession))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.reset").value(true));

        mockMvc.perform(get("/api/v1/admin/dashboard")
                .header("X-Session-Id", adminSession))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.documentCount").value(11))
            .andExpect(jsonPath("$.conversationCount").value(0))
            .andExpect(jsonPath("$.feedbackCount").value(0));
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
        var matcher = Pattern.compile("\"" + name + "\":\"([^\"]+)\"")
            .matcher(result.getResponse().getContentAsString());
        if (!matcher.find()) {
            throw new AssertionError("Response did not contain " + name + ".");
        }
        return matcher.group(1);
    }
}
