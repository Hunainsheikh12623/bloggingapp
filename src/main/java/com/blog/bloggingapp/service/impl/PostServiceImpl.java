package com.blog.bloggingapp.service.impl;

import com.blog.bloggingapp.entity.Blog;
import com.blog.bloggingapp.entity.Post;
import com.blog.bloggingapp.repository.PostRepository;
import com.blog.bloggingapp.service.BlogService;
import com.blog.bloggingapp.service.PostService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final BlogService blogService;

    @Override
    public Post createPost(Post post) {
        if (post.getBlog() != null && post.getBlog().getBlogId() != null) {
            Blog blog = blogService.getBlogById(post.getBlog().getBlogId());
            post.setBlog(blog);
        }
        return postRepository.save(post);
    }

    @Override
    public Post getPostById(Integer postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new EntityNotFoundException("Post not found with id: " + postId));
    }

    @Override
    public List<Post> getAllPosts() {
        return postRepository.findAll();
    }

    @Override
    public List<Post> getPostsByBlog(Integer blogId) {
        return postRepository.findByBlogBlogId(blogId);
    }

    @Override
    public List<Post> getPostsByStatus(String status) {
        return postRepository.findByPostStatus(status);
    }

    @Override
    public List<Post> getPostsByBlogAndStatus(Integer blogId, String status) {
        return postRepository.findByBlogBlogIdAndPostStatus(blogId, status);
    }

    @Override
    public List<Post> searchPosts(String keyword) {
        return postRepository.findByPostTitleContainingIgnoreCase(keyword);
    }

    @Override
    public Post updatePost(Integer postId, Post post) {
        Post existing = getPostById(postId);
        existing.setPostTitle(post.getPostTitle());
        existing.setPostSummary(post.getPostSummary());
        existing.setPostDescription(post.getPostDescription());
        existing.setFeaturedImage(post.getFeaturedImage());
        existing.setPostStatus(post.getPostStatus());
        existing.setIsCommentAllowed(post.getIsCommentAllowed());
        return postRepository.save(existing);
    }

    @Override
    public Post toggleCommentAllowed(Integer postId) {
        Post post = getPostById(postId);
        post.setIsCommentAllowed(!post.getIsCommentAllowed());
        return postRepository.save(post);
    }

    @Override
    public void deletePost(Integer postId) {
        getPostById(postId);
        postRepository.deleteById(postId);
    }
}
