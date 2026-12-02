package com.interntrack.notifications;

import com.interntrack.notifications.config.NotificationProperties;
import com.interntrack.notifications.security.ServiceApiKeyFilter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "notification.api-key=test-secret-key",
        "notification.mail-from=test@example.com"
})
class EmailNotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JavaMailSender javaMailSender;

    @Test
    void rejectsMissingApiKey() throws Exception {
        mockMvc.perform(post("/api/notifications/email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "recipient": "user@example.com",
                                  "subject": "Hello",
                                  "message": "Test body"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/notifications/email")
                        .header(ServiceApiKeyFilter.API_KEY_HEADER, "test-secret-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "recipient": "not-an-email",
                                  "subject": "",
                                  "message": ""
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void sendsEmailWithValidRequest() throws Exception {
        mockMvc.perform(post("/api/notifications/email")
                        .header(ServiceApiKeyFilter.API_KEY_HEADER, "test-secret-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "recipient": "intern@example.com",
                                  "subject": "Task assigned",
                                  "message": "You have a new task."
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.recipient").value("intern@example.com"));
    }
}
