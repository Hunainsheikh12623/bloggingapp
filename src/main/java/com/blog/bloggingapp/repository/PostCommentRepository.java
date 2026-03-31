package com.blog.bloggingapp.repository;

import com.blog.bloggingapp.entity.PostComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostCommentRepository extends JpaRepository<PostComment, Integer> {
    List<PostComment> findByPostPostId(Integer postId);
    List<PostComment> findByUserUserId(Integer userId);
    List<PostComment> findByPostPostIdAndIsActive(Integer postId, Boolean isActive);
}
