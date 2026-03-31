package com.blog.bloggingapp.service;

import com.blog.bloggingapp.entity.PostAttachment;

import java.util.List;

public interface PostAttachmentService {
    PostAttachment createAttachment(PostAttachment attachment);
    PostAttachment getAttachmentById(Integer attachmentId);
    List<PostAttachment> getAttachmentsByPost(Integer postId);
    List<PostAttachment> getActiveAttachmentsByPost(Integer postId);
    PostAttachment updateAttachment(Integer attachmentId, PostAttachment attachment);
    PostAttachment toggleAttachmentStatus(Integer attachmentId);
    void deleteAttachment(Integer attachmentId);
}
