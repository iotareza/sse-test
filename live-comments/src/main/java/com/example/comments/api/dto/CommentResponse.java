package com.example.comments.api.dto;

import com.example.comments.domain.Comment;
import com.example.comments.domain.ResourceType;

import java.time.Instant;
import java.util.UUID;

public record CommentResponse(
        UUID id,
        ResourceType resourceType,
        String resourceId,
        String userId,
        String message,
        Instant createdAt
) {
    public static CommentResponse from(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getResourceType(),
                comment.getResourceId(),
                comment.getUserId(),
                comment.getMessage(),
                comment.getCreatedAt()
        );
    }
}
