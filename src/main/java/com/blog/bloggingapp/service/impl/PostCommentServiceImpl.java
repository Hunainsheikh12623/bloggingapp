package com.blog.bloggingapp.service.impl;

import com.blog.bloggingapp.entity.Post;
import com.blog.bloggingapp.entity.PostComment;
import com.blog.bloggingapp.entity.User;
import com.blog.bloggingapp.repository.PostCommentRepository;
import com.blog.bloggingapp.service.PostCommentService;
import com.blog.bloggingapp.service.PostService;
import com.blog.bloggingapp.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostCommentServiceImpl implements PostCommentService {

    private final PostCommentRepository postCommentRepository;
    private final PostService postService;
    private final UserService userService;

    @Override
    public PostComment createComment(PostComment comment) {
        Post post = postService.getPostById(comment.getPost().getPostId());
        if (!post.getIsCommentAllowed()) {
            throw new IllegalStateException("Comments are not allowed on this post.");
        }
        comment.setPost(post);
        if (comment.getUser() != null && comment.getUser().getUserId() != null) {
            User user = userService.getUserById(comment.getUser().getUserId());
            comment.setUser(user);
        }

         // ✅ ADD THIS LINE — explicitly set isActive = true before saving
        comment.setIsActive(true);
        return postCommentRepository.save(comment);
    }

    @Override
    public PostComment getCommentById(Integer commentId) {
        return postCommentRepository.findById(commentId)
                .orElseThrow(() -> new EntityNotFoundException("Comment not found with id: " + commentId));
    }

    @Override
    public List<PostComment> getCommentsByPost(Integer postId) {
        return postCommentRepository.findByPostPostId(postId);
    }

    @Override
    public List<PostComment> getActiveCommentsByPost(Integer postId) {
        return postCommentRepository.findByPostPostIdAndIsActive(postId, true);
    }

    @Override
    public List<PostComment> getCommentsByUser(Integer userId) {
        return postCommentRepository.findByUserUserId(userId);
    }

    @Override
    public PostComment updateComment(Integer commentId, PostComment comment) {
        PostComment existing = getCommentById(commentId);
        existing.setComment(comment.getComment());
        return postCommentRepository.save(existing);
    }

    @Override
    public PostComment toggleCommentStatus(Integer commentId) {
        PostComment comment = getCommentById(commentId);
        comment.setIsActive(!comment.getIsActive());
        return postCommentRepository.save(comment);
    }

    @Override
    public void deleteComment(Integer commentId) {
        getCommentById(commentId);
        postCommentRepository.deleteById(commentId);
    }
}
