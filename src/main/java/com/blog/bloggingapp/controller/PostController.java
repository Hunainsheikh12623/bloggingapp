package com.blog.bloggingapp.controller;

import com.blog.bloggingapp.entity.Post;
import com.blog.bloggingapp.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public ResponseEntity<Post> createPost(@RequestBody Post post) {
        return ResponseEntity.status(HttpStatus.CREATED).body(postService.createPost(post));
    }

    @GetMapping("/{postId}")
    public ResponseEntity<Post> getPostById(@PathVariable Integer postId) {
        return ResponseEntity.ok(postService.getPostById(postId));
    }

    @GetMapping
    public ResponseEntity<List<Post>> getAllPosts() {
        return ResponseEntity.ok(postService.getAllPosts());
    }

    @GetMapping("/blog/{blogId}")
    public ResponseEntity<List<Post>> getPostsByBlog(@PathVariable Integer blogId) {
        return ResponseEntity.ok(postService.getPostsByBlog(blogId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Post>> getPostsByStatus(@PathVariable String status) {
        return ResponseEntity.ok(postService.getPostsByStatus(status));
    }

    @GetMapping("/blog/{blogId}/status/{status}")
    public ResponseEntity<List<Post>> getPostsByBlogAndStatus(
            @PathVariable Integer blogId,
            @PathVariable String status) {
        return ResponseEntity.ok(postService.getPostsByBlogAndStatus(blogId, status));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Post>> searchPosts(@RequestParam String keyword) {
        return ResponseEntity.ok(postService.searchPosts(keyword));
    }

    @PutMapping("/{postId}")
    public ResponseEntity<Post> updatePost(@PathVariable Integer postId, @RequestBody Post post) {
        return ResponseEntity.ok(postService.updatePost(postId, post));
    }

    @PatchMapping("/{postId}/toggle-comments")
    public ResponseEntity<Post> toggleCommentAllowed(@PathVariable Integer postId) {
        return ResponseEntity.ok(postService.toggleCommentAllowed(postId));
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(@PathVariable Integer postId) {
        postService.deletePost(postId);
        return ResponseEntity.noContent().build();
    }
}
