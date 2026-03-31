package com.blog.bloggingapp.controller;

import com.blog.bloggingapp.entity.PostComment;
import com.blog.bloggingapp.service.PostCommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class PostCommentController {

    private final PostCommentService postCommentService;

    @PostMapping
    public ResponseEntity<PostComment> createComment(@RequestBody PostComment comment) {
        return ResponseEntity.status(HttpStatus.CREATED).body(postCommentService.createComment(comment));
    }

    @GetMapping("/{commentId}")
    public ResponseEntity<PostComment> getCommentById(@PathVariable Integer commentId) {
        return ResponseEntity.ok(postCommentService.getCommentById(commentId));
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<List<PostComment>> getCommentsByPost(@PathVariable Integer postId) {
        return ResponseEntity.ok(postCommentService.getCommentsByPost(postId));
    }

    @GetMapping("/post/{postId}/active")
    public ResponseEntity<List<PostComment>> getActiveCommentsByPost(@PathVariable Integer postId) {
        return ResponseEntity.ok(postCommentService.getActiveCommentsByPost(postId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PostComment>> getCommentsByUser(@PathVariable Integer userId) {
        return ResponseEntity.ok(postCommentService.getCommentsByUser(userId));
    }

    @PutMapping("/{commentId}")
    public ResponseEntity<PostComment> updateComment(
            @PathVariable Integer commentId,
            @RequestBody PostComment comment) {
        return ResponseEntity.ok(postCommentService.updateComment(commentId, comment));
    }

    @PatchMapping("/{commentId}/toggle-status")
    public ResponseEntity<PostComment> toggleCommentStatus(@PathVariable Integer commentId) {
        return ResponseEntity.ok(postCommentService.toggleCommentStatus(commentId));
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(@PathVariable Integer commentId) {
        postCommentService.deleteComment(commentId);
        return ResponseEntity.noContent().build();
    }
}
