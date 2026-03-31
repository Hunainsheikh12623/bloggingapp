package com.blog.bloggingapp.controller;

import com.blog.bloggingapp.entity.PostAttachment;
import com.blog.bloggingapp.service.PostAttachmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attachments")
@RequiredArgsConstructor
public class PostAttachmentController {

    private final PostAttachmentService postAttachmentService;

    @PostMapping
    public ResponseEntity<PostAttachment> createAttachment(@RequestBody PostAttachment attachment) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(postAttachmentService.createAttachment(attachment));
    }

    @GetMapping("/{attachmentId}")
    public ResponseEntity<PostAttachment> getAttachmentById(@PathVariable Integer attachmentId) {
        return ResponseEntity.ok(postAttachmentService.getAttachmentById(attachmentId));
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<List<PostAttachment>> getAttachmentsByPost(@PathVariable Integer postId) {
        return ResponseEntity.ok(postAttachmentService.getAttachmentsByPost(postId));
    }

    @GetMapping("/post/{postId}/active")
    public ResponseEntity<List<PostAttachment>> getActiveAttachmentsByPost(@PathVariable Integer postId) {
        return ResponseEntity.ok(postAttachmentService.getActiveAttachmentsByPost(postId));
    }

    @PutMapping("/{attachmentId}")
    public ResponseEntity<PostAttachment> updateAttachment(
            @PathVariable Integer attachmentId,
            @RequestBody PostAttachment attachment) {
        return ResponseEntity.ok(postAttachmentService.updateAttachment(attachmentId, attachment));
    }

    @PatchMapping("/{attachmentId}/toggle-status")
    public ResponseEntity<PostAttachment> toggleAttachmentStatus(@PathVariable Integer attachmentId) {
        return ResponseEntity.ok(postAttachmentService.toggleAttachmentStatus(attachmentId));
    }

    @DeleteMapping("/{attachmentId}")
    public ResponseEntity<Void> deleteAttachment(@PathVariable Integer attachmentId) {
        postAttachmentService.deleteAttachment(attachmentId);
        return ResponseEntity.noContent().build();
    }
}
