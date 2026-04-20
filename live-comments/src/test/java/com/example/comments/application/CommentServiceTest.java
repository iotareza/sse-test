package com.example.comments.application;

import com.example.comments.api.dto.CommentResponse;
import com.example.comments.api.dto.CreateCommentRequest;
import com.example.comments.domain.Comment;
import com.example.comments.domain.ResourceType;
import com.example.comments.infrastructure.stream.SseBroadcaster;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentStoragePort storage;

    @Mock
    private SseBroadcaster broadcaster;

    @InjectMocks
    private CommentService commentService;

    @Test
    void createPersistsThenBroadcasts() {
        CreateCommentRequest request = new CreateCommentRequest(
                ResourceType.PAGE,
                "home",
                "user-1",
                "hello"
        );

        when(storage.save(any(Comment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CommentResponse response = commentService.create(request);

        assertThat(response.resourceType()).isEqualTo(ResourceType.PAGE);
        assertThat(response.resourceId()).isEqualTo("home");
        assertThat(response.userId()).isEqualTo("user-1");
        assertThat(response.message()).isEqualTo("hello");

        ArgumentCaptor<Comment> savedCaptor = ArgumentCaptor.forClass(Comment.class);
        verify(storage).save(savedCaptor.capture());
        Comment saved = savedCaptor.getValue();
        assertThat(saved.getId()).isNotNull();

        ArgumentCaptor<Comment> broadcastCaptor = ArgumentCaptor.forClass(Comment.class);
        verify(broadcaster).broadcast(broadcastCaptor.capture());
        assertThat(broadcastCaptor.getValue().getId()).isEqualTo(saved.getId());
    }

    @Test
    void historyMapsFromStorage() {
        UUID id = UUID.randomUUID();
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        Comment row = new Comment(id, ResourceType.VIDEO, "v-9", "u", "msg", now);
        when(storage.findHistory(ResourceType.VIDEO, "v-9", PageRequest.of(0, 10)))
                .thenReturn(new PageImpl<>(List.of(row)));

        var page = commentService.history(ResourceType.VIDEO, "v-9", PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().get(0).id()).isEqualTo(id);
    }
}
