package com.blog.bloggingapp.controller;

import com.blog.bloggingapp.entity.UserFeedback;
import com.blog.bloggingapp.service.UserFeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedbacks")
@RequiredArgsConstructor
public class UserFeedbackController {

    private final UserFeedbackService userFeedbackService;

    @PostMapping
    public ResponseEntity<UserFeedback> submitFeedback(@RequestBody UserFeedback feedback) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userFeedbackService.submitFeedback(feedback));
    }

    @GetMapping("/{feedbackId}")
    public ResponseEntity<UserFeedback> getFeedbackById(@PathVariable Integer feedbackId) {
        return ResponseEntity.ok(userFeedbackService.getFeedbackById(feedbackId));
    }

    @GetMapping
    public ResponseEntity<List<UserFeedback>> getAllFeedbacks() {
        return ResponseEntity.ok(userFeedbackService.getAllFeedbacks());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UserFeedback>> getFeedbacksByUser(@PathVariable Integer userId) {
        return ResponseEntity.ok(userFeedbackService.getFeedbacksByUser(userId));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<List<UserFeedback>> getFeedbacksByEmail(@PathVariable String email) {
        return ResponseEntity.ok(userFeedbackService.getFeedbacksByEmail(email));
    }

    @DeleteMapping("/{feedbackId}")
    public ResponseEntity<Void> deleteFeedback(@PathVariable Integer feedbackId) {
        userFeedbackService.deleteFeedback(feedbackId);
        return ResponseEntity.noContent().build();
    }
}
