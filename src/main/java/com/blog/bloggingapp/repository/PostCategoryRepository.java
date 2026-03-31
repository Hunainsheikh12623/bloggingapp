package com.blog.bloggingapp.repository;

import com.blog.bloggingapp.entity.PostCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostCategoryRepository extends JpaRepository<PostCategory, Integer> {
    List<PostCategory> findByPostPostId(Integer postId);
    List<PostCategory> findByCategoryCategoryId(Integer categoryId);
    boolean existsByPostPostIdAndCategoryCategoryId(Integer postId, Integer categoryId);
    void deleteByPostPostIdAndCategoryCategoryId(Integer postId, Integer categoryId);
}
