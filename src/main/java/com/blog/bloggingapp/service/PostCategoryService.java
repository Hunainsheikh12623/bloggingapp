package com.blog.bloggingapp.service;

import com.blog.bloggingapp.entity.PostCategory;

import java.util.List;

public interface PostCategoryService {
    PostCategory assignCategoryToPost(Integer postId, Integer categoryId);
    List<PostCategory> getCategoriesByPost(Integer postId);
    List<PostCategory> getPostsByCategory(Integer categoryId);
    void removeCategoryFromPost(Integer postId, Integer categoryId);
    void deletePostCategory(Integer postCategoryId);
}
