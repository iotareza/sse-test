package com.example.comments.application;

import com.example.comments.api.CommentResponse;
import com.example.comments.api.CreateCommentRequest;
import com.example.comments.domain.Comment;
import com.example.comments.domain.ResourceType;
import com.example.comments.infrastructure.stream.SseBroadcaster;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class CommentService {

    private final CommentStoragePort storage;
    private final SseBroadcaster broadcaster;

    public CommentService(CommentStoragePort storage, SseBroadcaster broadcaster) {
        this.storage = storage;
        this.broadcaster = broadcaster;
    }

    @Transactional
    public CommentResponse create(CreateCommentRequest request) {
        Comment comment = new Comment(
                UUID.randomUUID(),
                request.resourceType(),
                request.resourceId(),
                request.userId(),
                request.message(),
                Instant.now()
        );
        Comment saved = storage.save(comment);
        broadcaster.broadcast(saved);
        return CommentResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public Page<CommentResponse> history(ResourceType resourceType, String resourceId, Pageable pageable) {
        return storage.findHistory(resourceType, resourceId, pageable).map(CommentResponse::from);
    }
}
