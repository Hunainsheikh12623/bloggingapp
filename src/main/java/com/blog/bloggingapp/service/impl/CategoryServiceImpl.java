package com.blog.bloggingapp.service.impl;

import com.blog.bloggingapp.entity.Category;
import com.blog.bloggingapp.repository.CategoryRepository;
import com.blog.bloggingapp.service.CategoryService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    public Category createCategory(Category category) {
        return categoryRepository.save(category);
    }

    @Override
    public Category getCategoryById(Integer categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + categoryId));
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public List<Category> getCategoriesByStatus(String status) {
        return categoryRepository.findByCategoryStatus(status);
    }

    @Override
    public List<Category> searchCategories(String keyword) {
        return categoryRepository.findByCategoryTitleContainingIgnoreCase(keyword);
    }

    @Override
    public Category updateCategory(Integer categoryId, Category category) {
        Category existing = getCategoryById(categoryId);
        existing.setCategoryTitle(category.getCategoryTitle());
        existing.setCategoryDescription(category.getCategoryDescription());
        existing.setCategoryStatus(category.getCategoryStatus());
        return categoryRepository.save(existing);
    }

    @Override
    public void deleteCategory(Integer categoryId) {
        getCategoryById(categoryId);
        categoryRepository.deleteById(categoryId);
    }
}
