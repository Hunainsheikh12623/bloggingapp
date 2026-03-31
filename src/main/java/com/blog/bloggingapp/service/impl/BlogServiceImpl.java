package com.blog.bloggingapp.service.impl;

import com.blog.bloggingapp.entity.Blog;
import com.blog.bloggingapp.entity.User;
import com.blog.bloggingapp.repository.BlogRepository;
import com.blog.bloggingapp.service.BlogService;
import com.blog.bloggingapp.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BlogServiceImpl implements BlogService {

    private final BlogRepository blogRepository;
    private final UserService userService;

    @Override
    public Blog createBlog(Blog blog) {
        // Validate user exists
        if (blog.getUser() != null && blog.getUser().getUserId() != null) {
            User user = userService.getUserById(blog.getUser().getUserId());
            blog.setUser(user);
        }
        return blogRepository.save(blog);
    }

    @Override
    public Blog getBlogById(Integer blogId) {
        return blogRepository.findById(blogId)
                .orElseThrow(() -> new EntityNotFoundException("Blog not found with id: " + blogId));
    }

    @Override
    public List<Blog> getAllBlogs() {
        return blogRepository.findAll();
    }

    @Override
    public List<Blog> getBlogsByUser(Integer userId) {
        return blogRepository.findByUserUserId(userId);
    }

    @Override
    public List<Blog> getBlogsByStatus(String status) {
        return blogRepository.findByBlogStatus(status);
    }

    @Override
    public List<Blog> searchBlogs(String keyword) {
        return blogRepository.findByBlogTitleContainingIgnoreCase(keyword);
    }

    @Override
    public Blog updateBlog(Integer blogId, Blog blog) {
        Blog existing = getBlogById(blogId);
        existing.setBlogTitle(blog.getBlogTitle());
        existing.setBlogDescription(blog.getBlogDescription());
        existing.setBlogImage(blog.getBlogImage());
        existing.setBlogStatus(blog.getBlogStatus());
        return blogRepository.save(existing);
    }

    @Override
    public void deleteBlog(Integer blogId) {
        getBlogById(blogId);
        blogRepository.deleteById(blogId);
    }
}
