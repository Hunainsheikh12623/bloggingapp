package com.blog.bloggingapp.repository;

import com.blog.bloggingapp.entity.FollowingBlog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FollowingBlogRepository extends JpaRepository<FollowingBlog, Integer> {
    List<FollowingBlog> findByFollowerUserId(Integer followerId);
    List<FollowingBlog> findByBlogFollowingBlogId(Integer blogId);
    Optional<FollowingBlog> findByFollowerUserIdAndBlogFollowingBlogId(Integer followerId, Integer blogId);
    boolean existsByFollowerUserIdAndBlogFollowingBlogId(Integer followerId, Integer blogId);
    List<FollowingBlog> findByFollowerUserIdAndStatus(Integer followerId, String status);
}
