package com.blog.bloggingapp.controller;

import com.blog.bloggingapp.entity.Blog;
import com.blog.bloggingapp.service.BlogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/blogs")
@RequiredArgsConstructor
public class BlogController {

    private final BlogService blogService;

    @PostMapping
    public ResponseEntity<Blog> createBlog(@RequestBody Blog blog) {
        return ResponseEntity.status(HttpStatus.CREATED).body(blogService.createBlog(blog));
    }

    @GetMapping("/{blogId}")
    public ResponseEntity<Blog> getBlogById(@PathVariable Integer blogId) {
        return ResponseEntity.ok(blogService.getBlogById(blogId));
    }

    @GetMapping
    public ResponseEntity<List<Blog>> getAllBlogs() {
        return ResponseEntity.ok(blogService.getAllBlogs());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Blog>> getBlogsByUser(@PathVariable Integer userId) {
        return ResponseEntity.ok(blogService.getBlogsByUser(userId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Blog>> getBlogsByStatus(@PathVariable String status) {
        return ResponseEntity.ok(blogService.getBlogsByStatus(status));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Blog>> searchBlogs(@RequestParam String keyword) {
        return ResponseEntity.ok(blogService.searchBlogs(keyword));
    }

    @PutMapping("/{blogId}")
    public ResponseEntity<Blog> updateBlog(@PathVariable Integer blogId, @RequestBody Blog blog) {
        return ResponseEntity.ok(blogService.updateBlog(blogId, blog));
    }

    @DeleteMapping("/{blogId}")
    public ResponseEntity<Void> deleteBlog(@PathVariable Integer blogId) {
        blogService.deleteBlog(blogId);
        return ResponseEntity.noContent().build();
    }
}
