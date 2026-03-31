package com.blog.bloggingapp.service;

import com.blog.bloggingapp.entity.Post;

import java.util.List;

public interface PostService {
    Post createPost(Post post);
    Post getPostById(Integer postId);
    List<Post> getAllPosts();
    List<Post> getPostsByBlog(Integer blogId);
    List<Post> getPostsByStatus(String status);
    List<Post> getPostsByBlogAndStatus(Integer blogId, String status);
    List<Post> searchPosts(String keyword);
    Post updatePost(Integer postId, Post post);
    Post toggleCommentAllowed(Integer postId);
    void deletePost(Integer postId);
}
