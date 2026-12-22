package com.bankmind.audit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AdminAuditApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void auditApiIsAdminOnlyAndDoesNotExposeSessionTokens() throws Exception {
        String session = login("admin");

        MvcResult auditResult = mockMvc.perform(get("/api/v1/admin/audit")
                .header("X-Session-Id", session))
            .andExpect(status().isOk())
            .andReturn();

        assertFalse(auditResult.getResponse().getContentAsString().contains(session));

        mockMvc.perform(get("/api/v1/admin/audit"))
            .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/audit").header("X-Session-Id", login("john.cs")))
            .andExpect(status().isForbidden());
    }

    private String login(String username) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"demo123\"}"))
            .andExpect(status().isOk())
            .andReturn();
        var matcher = Pattern.compile("\"sessionId\":\"([^\"]+)\"")
            .matcher(result.getResponse().getContentAsString());
        if (!matcher.find()) {
            throw new AssertionError("Login response did not contain a session ID.");
        }
        return matcher.group(1);
    }
}
