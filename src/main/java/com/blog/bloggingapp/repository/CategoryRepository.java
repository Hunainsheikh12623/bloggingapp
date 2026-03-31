package com.blog.bloggingapp.repository;

import com.blog.bloggingapp.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Integer> {
    List<Category> findByCategoryStatus(String categoryStatus);
    List<Category> findByCategoryTitleContainingIgnoreCase(String keyword);
}
