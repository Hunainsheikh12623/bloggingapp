package com.blog.bloggingapp.service;

import com.blog.bloggingapp.entity.FollowingBlog;

import java.util.List;

public interface FollowingBlogService {
    FollowingBlog followBlog(Integer followerId, Integer blogId);
    FollowingBlog unfollowBlog(Integer followerId, Integer blogId);
    List<FollowingBlog> getBlogsFollowedByUser(Integer userId);
    List<FollowingBlog> getFollowersByBlog(Integer blogId);
    boolean isFollowing(Integer followerId, Integer blogId);
    FollowingBlog getFollowById(Integer followId);
    void deleteFollow(Integer followId);
}
