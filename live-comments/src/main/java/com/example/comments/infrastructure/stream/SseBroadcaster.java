package com.example.comments.infrastructure.stream;

import com.example.comments.api.CommentResponse;
import com.example.comments.domain.Comment;
import com.example.comments.domain.ResourceType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

@Component
public class SseBroadcaster {

    private static final Logger log = LoggerFactory.getLogger(SseBroadcaster.class);

    private final ObjectMapper objectMapper;
    private final Map<String, CopyOnWriteArrayList<SseEmitter>> emittersByResourceKey = new ConcurrentHashMap<>();

    public SseBroadcaster(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public SseEmitter subscribe(ResourceType resourceType, String resourceId) {
        SseEmitter emitter = new SseEmitter(TimeUnit.MINUTES.toMillis(30));
        String key = resourceKey(resourceType, resourceId);
        CopyOnWriteArrayList<SseEmitter> list =
                emittersByResourceKey.computeIfAbsent(key, k -> new CopyOnWriteArrayList<>());
        list.add(emitter);

        Runnable remove = () -> {
            list.remove(emitter);
            if (list.isEmpty()) {
                emittersByResourceKey.remove(key, list);
            }
        };
        emitter.onCompletion(remove);
        emitter.onTimeout(remove);
        emitter.onError(e -> remove.run());

        try {
            emitter.send(
                    SseEmitter.event()
                            .name("ready")
                            .data("{\"ok\":true}", MediaType.APPLICATION_JSON)
            );
        } catch (IOException e) {
            log.debug("SSE ready ping failed, closing emitter", e);
            emitter.complete();
        }

        return emitter;
    }

    public void broadcast(Comment comment) {
        String key = resourceKey(comment.getResourceType(), comment.getResourceId());
        CopyOnWriteArrayList<SseEmitter> list = emittersByResourceKey.get(key);
        if (list == null || list.isEmpty()) {
            return;
        }

        CommentResponse dto = CommentResponse.from(comment);
        String json;
        try {
            json = objectMapper.writeValueAsString(dto);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize comment for SSE", e);
            return;
        }

        for (SseEmitter emitter : list) {
            try {
                emitter.send(
                        SseEmitter.event()
                                .name("comment")
                                .data(json, MediaType.APPLICATION_JSON)
                );
            } catch (IOException e) {
                log.debug("Removing SSE subscriber after send failure", e);
                emitter.complete();
            }
        }
    }

    private static String resourceKey(ResourceType resourceType, String resourceId) {
        return resourceType.name() + ":" + resourceId;
    }
}
