package com.blog.bloggingapp.controller;

import com.blog.bloggingapp.entity.PostCategory;
import com.blog.bloggingapp.service.PostCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/post-categories")
@RequiredArgsConstructor
public class PostCategoryController {

    private final PostCategoryService postCategoryService;

    @PostMapping("/post/{postId}/category/{categoryId}")
    public ResponseEntity<PostCategory> assignCategoryToPost(
            @PathVariable Integer postId,
            @PathVariable Integer categoryId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(postCategoryService.assignCategoryToPost(postId, categoryId));
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<List<PostCategory>> getCategoriesByPost(@PathVariable Integer postId) {
        return ResponseEntity.ok(postCategoryService.getCategoriesByPost(postId));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<PostCategory>> getPostsByCategory(@PathVariable Integer categoryId) {
        return ResponseEntity.ok(postCategoryService.getPostsByCategory(categoryId));
    }

    @DeleteMapping("/post/{postId}/category/{categoryId}")
    public ResponseEntity<Void> removeCategoryFromPost(
            @PathVariable Integer postId,
            @PathVariable Integer categoryId) {
        postCategoryService.removeCategoryFromPost(postId, categoryId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{postCategoryId}")
    public ResponseEntity<Void> deletePostCategory(@PathVariable Integer postCategoryId) {
        postCategoryService.deletePostCategory(postCategoryId);
        return ResponseEntity.noContent().build();
    }
}
