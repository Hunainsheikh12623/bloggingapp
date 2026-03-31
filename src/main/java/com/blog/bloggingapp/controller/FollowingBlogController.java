package com.blog.bloggingapp.controller;

import com.blog.bloggingapp.entity.FollowingBlog;
import com.blog.bloggingapp.service.FollowingBlogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/follow")
@RequiredArgsConstructor
public class FollowingBlogController {

    private final FollowingBlogService followingBlogService;

    @PostMapping("/user/{followerId}/blog/{blogId}")
    public ResponseEntity<FollowingBlog> followBlog(
            @PathVariable Integer followerId,
            @PathVariable Integer blogId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(followingBlogService.followBlog(followerId, blogId));
    }

    @PatchMapping("/user/{followerId}/blog/{blogId}/unfollow")
    public ResponseEntity<FollowingBlog> unfollowBlog(
            @PathVariable Integer followerId,
            @PathVariable Integer blogId) {
        return ResponseEntity.ok(followingBlogService.unfollowBlog(followerId, blogId));
    }

    @GetMapping("/user/{userId}/blogs")
    public ResponseEntity<List<FollowingBlog>> getBlogsFollowedByUser(@PathVariable Integer userId) {
        return ResponseEntity.ok(followingBlogService.getBlogsFollowedByUser(userId));
    }

    @GetMapping("/blog/{blogId}/followers")
    public ResponseEntity<List<FollowingBlog>> getFollowersByBlog(@PathVariable Integer blogId) {
        return ResponseEntity.ok(followingBlogService.getFollowersByBlog(blogId));
    }

    @GetMapping("/user/{followerId}/blog/{blogId}/status")
    public ResponseEntity<Boolean> isFollowing(
            @PathVariable Integer followerId,
            @PathVariable Integer blogId) {
        return ResponseEntity.ok(followingBlogService.isFollowing(followerId, blogId));
    }

    @GetMapping("/{followId}")
    public ResponseEntity<FollowingBlog> getFollowById(@PathVariable Integer followId) {
        return ResponseEntity.ok(followingBlogService.getFollowById(followId));
    }

    @DeleteMapping("/{followId}")
    public ResponseEntity<Void> deleteFollow(@PathVariable Integer followId) {
        followingBlogService.deleteFollow(followId);
        return ResponseEntity.noContent().build();
    }
}
