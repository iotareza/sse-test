package com.example.comments.infrastructure.persistence;

import com.example.comments.application.CommentStoragePort;
import com.example.comments.domain.Comment;
import com.example.comments.domain.ResourceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class JpaCommentStorageAdapter implements CommentStoragePort {

    private final JpaCommentRepository repository;

    public JpaCommentStorageAdapter(JpaCommentRepository repository) {
        this.repository = repository;
    }

    @Override
    public Comment save(Comment comment) {
        return repository.save(comment);
    }

    @Override
    public Page<Comment> findHistory(ResourceType resourceType, String resourceId, Pageable pageable) {
        return repository.findByResourceTypeAndResourceIdOrderByCreatedAtDesc(resourceType, resourceId, pageable);
    }
}
