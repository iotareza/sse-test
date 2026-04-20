package com.example.comments.api.dto;

import com.example.comments.domain.ResourceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateCommentRequest(
        @NotNull ResourceType resourceType,
        @NotBlank @Size(max = 256) String resourceId,
        @NotBlank @Size(max = 128) String userId,
        @NotBlank @Size(max = 4000) String message
) {
}
