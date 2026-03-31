package com.blog.bloggingapp.service;

import com.blog.bloggingapp.entity.PostComment;

import java.util.List;

public interface PostCommentService {
    PostComment createComment(PostComment comment);
    PostComment getCommentById(Integer commentId);
    List<PostComment> getCommentsByPost(Integer postId);
    List<PostComment> getActiveCommentsByPost(Integer postId);
    List<PostComment> getCommentsByUser(Integer userId);
    PostComment updateComment(Integer commentId, PostComment comment);
    PostComment toggleCommentStatus(Integer commentId);
    void deleteComment(Integer commentId);
}
