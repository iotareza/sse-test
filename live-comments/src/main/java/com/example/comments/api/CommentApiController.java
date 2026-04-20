package com.example.comments.api;

import com.example.comments.api.dto.CommentHistoryPage;
import com.example.comments.api.dto.CommentResponse;
import com.example.comments.api.dto.CreateCommentRequest;
import com.example.comments.application.CommentService;
import com.example.comments.domain.ResourceType;
import com.example.comments.infrastructure.stream.SseBroadcaster;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentApiController {

    private final CommentService commentService;
    private final SseBroadcaster sseBroadcaster;

    @PostMapping
    public ResponseEntity<CommentResponse> create(@Valid @RequestBody CreateCommentRequest request) {
        return ResponseEntity.ok(commentService.create(request));
    }

    @GetMapping("/history")
    public CommentHistoryPage history(
            @RequestParam ResourceType resourceType,
            @RequestParam String resourceId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        return CommentHistoryPage.from(
                commentService.history(resourceType, resourceId, PageRequest.of(page, Math.min(size, 200)))
        );
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(
            @RequestParam ResourceType resourceType,
            @RequestParam String resourceId
    ) {
        return sseBroadcaster.subscribe(resourceType, resourceId);
    }
}
