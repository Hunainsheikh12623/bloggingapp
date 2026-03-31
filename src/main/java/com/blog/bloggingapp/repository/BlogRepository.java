package com.blog.bloggingapp.repository;

import com.blog.bloggingapp.entity.Blog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlogRepository extends JpaRepository<Blog, Integer> {
    List<Blog> findByUserUserId(Integer userId);
    List<Blog> findByBlogStatus(String blogStatus);
    List<Blog> findByBlogTitleContainingIgnoreCase(String keyword);
}
