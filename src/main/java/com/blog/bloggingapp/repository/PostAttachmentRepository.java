package com.blog.bloggingapp.repository;

import com.blog.bloggingapp.entity.PostAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostAttachmentRepository extends JpaRepository<PostAttachment, Integer> {
    List<PostAttachment> findByPostPostId(Integer postId);
    List<PostAttachment> findByPostPostIdAndIsActive(Integer postId, Boolean isActive);
}
