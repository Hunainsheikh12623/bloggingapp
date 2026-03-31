package com.blog.bloggingapp.repository;

import com.blog.bloggingapp.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Integer> {
    List<Post> findByBlogBlogId(Integer blogId);
    List<Post> findByPostStatus(String postStatus);
    List<Post> findByBlogBlogIdAndPostStatus(Integer blogId, String postStatus);
    List<Post> findByPostTitleContainingIgnoreCase(String keyword);
}
