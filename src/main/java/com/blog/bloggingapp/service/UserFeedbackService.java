package com.blog.bloggingapp.service;

import com.blog.bloggingapp.entity.UserFeedback;

import java.util.List;

public interface UserFeedbackService {
    UserFeedback submitFeedback(UserFeedback feedback);
    UserFeedback getFeedbackById(Integer feedbackId);
    List<UserFeedback> getAllFeedbacks();
    List<UserFeedback> getFeedbacksByUser(Integer userId);
    List<UserFeedback> getFeedbacksByEmail(String email);
    void deleteFeedback(Integer feedbackId);
}
