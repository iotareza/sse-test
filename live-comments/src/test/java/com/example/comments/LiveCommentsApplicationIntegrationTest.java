package com.example.comments;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LiveCommentsApplicationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void postThenHistory() throws Exception {
        mockMvc.perform(
                        post("/api/comments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                          "resourceType": "PAGE",
                                          "resourceId": "integration-page",
                                          "userId": "tester",
                                          "message": "first"
                                        }
                                        """)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resourceId").value("integration-page"));

        mockMvc.perform(
                        get("/api/comments/history")
                                .param("resourceType", "PAGE")
                                .param("resourceId", "integration-page")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].message").value("first"));
    }

    @Test
    void streamEndpointReturnsSse() throws Exception {
        MvcResult result = mockMvc.perform(
                        get("/api/comments/stream")
                                .param("resourceType", "VIDEO")
                                .param("resourceId", "v-1")
                                .accept(MediaType.TEXT_EVENT_STREAM)
                )
                .andExpect(status().isOk())
                .andReturn();

        String contentType = result.getResponse().getContentType();
        assertThat(contentType).contains("text/event-stream");
    }
}
