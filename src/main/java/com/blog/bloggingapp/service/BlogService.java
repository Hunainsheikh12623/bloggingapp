package com.blog.bloggingapp.service;

import com.blog.bloggingapp.entity.Blog;

import java.util.List;

public interface BlogService {
    Blog createBlog(Blog blog);
    Blog getBlogById(Integer blogId);
    List<Blog> getAllBlogs();
    List<Blog> getBlogsByUser(Integer userId);
    List<Blog> getBlogsByStatus(String status);
    List<Blog> searchBlogs(String keyword);
    Blog updateBlog(Integer blogId, Blog blog);
    void deleteBlog(Integer blogId);
}
