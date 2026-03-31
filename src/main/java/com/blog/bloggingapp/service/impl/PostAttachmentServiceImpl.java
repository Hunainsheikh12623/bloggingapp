package com.blog.bloggingapp.service.impl;

import com.blog.bloggingapp.entity.Post;
import com.blog.bloggingapp.entity.PostAttachment;
import com.blog.bloggingapp.repository.PostAttachmentRepository;
import com.blog.bloggingapp.service.PostAttachmentService;
import com.blog.bloggingapp.service.PostService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostAttachmentServiceImpl implements PostAttachmentService {

    private final PostAttachmentRepository postAttachmentRepository;
    private final PostService postService;

    @Override
    public PostAttachment createAttachment(PostAttachment attachment) {
        if (attachment.getPost() != null && attachment.getPost().getPostId() != null) {
            Post post = postService.getPostById(attachment.getPost().getPostId());
            attachment.setPost(post);
        }
        // ✅ ADD THIS LINE
        attachment.setIsActive(true);
        return postAttachmentRepository.save(attachment);
    }

    @Override
    public PostAttachment getAttachmentById(Integer attachmentId) {
        return postAttachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new EntityNotFoundException("Attachment not found with id: " + attachmentId));
    }

    @Override
    public List<PostAttachment> getAttachmentsByPost(Integer postId) {
        return postAttachmentRepository.findByPostPostId(postId);
    }

    @Override
    public List<PostAttachment> getActiveAttachmentsByPost(Integer postId) {
        return postAttachmentRepository.findByPostPostIdAndIsActive(postId, true);
    }

    @Override
    public PostAttachment updateAttachment(Integer attachmentId, PostAttachment attachment) {
        PostAttachment existing = getAttachmentById(attachmentId);
        existing.setPostAttachmentTitle(attachment.getPostAttachmentTitle());
        existing.setPostAttachmentPath(attachment.getPostAttachmentPath());
        existing.setIsActive(attachment.getIsActive());
        return postAttachmentRepository.save(existing);
    }

    @Override
    public PostAttachment toggleAttachmentStatus(Integer attachmentId) {
        PostAttachment attachment = getAttachmentById(attachmentId);
        attachment.setIsActive(!attachment.getIsActive());
        return postAttachmentRepository.save(attachment);
    }

    @Override
    public void deleteAttachment(Integer attachmentId) {
        getAttachmentById(attachmentId);
        postAttachmentRepository.deleteById(attachmentId);
    }
}
