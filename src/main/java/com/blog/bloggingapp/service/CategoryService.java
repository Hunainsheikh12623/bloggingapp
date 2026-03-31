package com.blog.bloggingapp.service;

import com.blog.bloggingapp.entity.Category;

import java.util.List;

public interface CategoryService {
    Category createCategory(Category category);
    Category getCategoryById(Integer categoryId);
    List<Category> getAllCategories();
    List<Category> getCategoriesByStatus(String status);
    List<Category> searchCategories(String keyword);
    Category updateCategory(Integer categoryId, Category category);
    void deleteCategory(Integer categoryId);
}
