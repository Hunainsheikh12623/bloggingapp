package com.blog.bloggingapp.service.impl;

import com.blog.bloggingapp.entity.Blog;
import com.blog.bloggingapp.entity.FollowingBlog;
import com.blog.bloggingapp.entity.User;
import com.blog.bloggingapp.repository.FollowingBlogRepository;
import com.blog.bloggingapp.service.BlogService;
import com.blog.bloggingapp.service.FollowingBlogService;
import com.blog.bloggingapp.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FollowingBlogServiceImpl implements FollowingBlogService {

    private final FollowingBlogRepository followingBlogRepository;
    private final UserService userService;
    private final BlogService blogService;

    @Override
    public FollowingBlog followBlog(Integer followerId, Integer blogId) {
        if (followingBlogRepository.existsByFollowerUserIdAndBlogFollowingBlogId(followerId, blogId)) {
            throw new IllegalArgumentException("User is already following this blog.");
        }
        User follower = userService.getUserById(followerId);
        Blog blog = blogService.getBlogById(blogId);
        FollowingBlog follow = FollowingBlog.builder()
                .follower(follower)
                .blogFollowing(blog)
                .status("ACTIVE")
                .build();
        return followingBlogRepository.save(follow);
    }

    @Override
    public FollowingBlog unfollowBlog(Integer followerId, Integer blogId) {
        FollowingBlog follow = followingBlogRepository
                .findByFollowerUserIdAndBlogFollowingBlogId(followerId, blogId)
                .orElseThrow(() -> new EntityNotFoundException("Follow record not found."));
        follow.setStatus("INACTIVE");
        return followingBlogRepository.save(follow);
    }

    @Override
    public List<FollowingBlog> getBlogsFollowedByUser(Integer userId) {
        return followingBlogRepository.findByFollowerUserId(userId);
    }

    @Override
    public List<FollowingBlog> getFollowersByBlog(Integer blogId) {
        return followingBlogRepository.findByBlogFollowingBlogId(blogId);
    }

    @Override
    public boolean isFollowing(Integer followerId, Integer blogId) {
        return followingBlogRepository.existsByFollowerUserIdAndBlogFollowingBlogId(followerId, blogId);
    }

    @Override
    public FollowingBlog getFollowById(Integer followId) {
        return followingBlogRepository.findById(followId)
                .orElseThrow(() -> new EntityNotFoundException("Follow record not found with id: " + followId));
    }

    @Override
    public void deleteFollow(Integer followId) {
        getFollowById(followId);
        followingBlogRepository.deleteById(followId);
    }
}
