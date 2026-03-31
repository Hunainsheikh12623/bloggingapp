package com.blog.bloggingapp.service.impl;

import com.blog.bloggingapp.entity.Category;
import com.blog.bloggingapp.entity.Post;
import com.blog.bloggingapp.entity.PostCategory;
import com.blog.bloggingapp.repository.PostCategoryRepository;
import com.blog.bloggingapp.service.CategoryService;
import com.blog.bloggingapp.service.PostCategoryService;
import com.blog.bloggingapp.service.PostService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostCategoryServiceImpl implements PostCategoryService {

    private final PostCategoryRepository postCategoryRepository;
    private final PostService postService;
    private final CategoryService categoryService;

    @Override
    public PostCategory assignCategoryToPost(Integer postId, Integer categoryId) {
        if (postCategoryRepository.existsByPostPostIdAndCategoryCategoryId(postId, categoryId)) {
            throw new IllegalArgumentException("Category already assigned to this post.");
        }
        Post post = postService.getPostById(postId);
        Category category = categoryService.getCategoryById(categoryId);
        PostCategory postCategory = PostCategory.builder()
                .post(post)
                .category(category)
                .build();
        return postCategoryRepository.save(postCategory);
    }

    @Override
    public List<PostCategory> getCategoriesByPost(Integer postId) {
        return postCategoryRepository.findByPostPostId(postId);
    }

    @Override
    public List<PostCategory> getPostsByCategory(Integer categoryId) {
        return postCategoryRepository.findByCategoryCategoryId(categoryId);
    }

    @Override
    @Transactional
    public void removeCategoryFromPost(Integer postId, Integer categoryId) {
        postCategoryRepository.deleteByPostPostIdAndCategoryCategoryId(postId, categoryId);
    }

    @Override
    public void deletePostCategory(Integer postCategoryId) {
        if (!postCategoryRepository.existsById(postCategoryId)) {
            throw new EntityNotFoundException("PostCategory not found with id: " + postCategoryId);
        }
        postCategoryRepository.deleteById(postCategoryId);
    }
}
