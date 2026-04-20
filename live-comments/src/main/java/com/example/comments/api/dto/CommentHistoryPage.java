package com.example.comments.api.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record CommentHistoryPage(
        List<CommentResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static CommentHistoryPage from(Page<CommentResponse> page) {
        return new CommentHistoryPage(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
