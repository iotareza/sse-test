package com.example.comments.api;

import com.example.comments.api.dto.CommentResponse;
import com.example.comments.api.dto.CreateCommentRequest;
import com.example.comments.application.CommentService;
import com.example.comments.domain.ResourceType;
import com.example.comments.infrastructure.stream.SseBroadcaster;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CommentApiController.class)
class CommentApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CommentService commentService;

    @MockBean
    private SseBroadcaster sseBroadcaster;

    @Test
    void postCommentReturnsOk() throws Exception {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        when(commentService.create(any(CreateCommentRequest.class)))
                .thenReturn(new CommentResponse(id, ResourceType.DOCUMENT, "doc-1", "alice", "hi", now));

        mockMvc.perform(
                        post("/api/comments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                          "resourceType": "DOCUMENT",
                                          "resourceId": "doc-1",
                                          "userId": "alice",
                                          "message": "hi"
                                        }
                                        """)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.message").value("hi"));

        verify(commentService).create(any(CreateCommentRequest.class));
    }

    @Test
    void historyReturnsPage() throws Exception {
        UUID id = UUID.randomUUID();
        Instant now = Instant.parse("2026-04-01T12:00:00Z");
        when(commentService.history(eq(ResourceType.PAGE), eq("p1"), any()))
                .thenReturn(new PageImpl<>(List.of(new CommentResponse(id, ResourceType.PAGE, "p1", "u", "m", now))));

        mockMvc.perform(
                        get("/api/comments/history")
                                .param("resourceType", "PAGE")
                                .param("resourceId", "p1")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].resourceId").value("p1"));
    }
}
