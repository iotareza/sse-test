package com.example.comments.application;

import com.example.comments.domain.Comment;
import com.example.comments.domain.ResourceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CommentStoragePort {

    Comment save(Comment comment);

    Page<Comment> findHistory(ResourceType resourceType, String resourceId, Pageable pageable);
}
