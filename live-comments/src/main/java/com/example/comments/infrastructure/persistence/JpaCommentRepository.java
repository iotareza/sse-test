package com.example.comments.infrastructure.persistence;

import com.example.comments.domain.Comment;
import com.example.comments.domain.ResourceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaCommentRepository extends JpaRepository<Comment, UUID> {

    Page<Comment> findByResourceTypeAndResourceIdOrderByCreatedAtDesc(
            ResourceType resourceType,
            String resourceId,
            Pageable pageable
    );
}
