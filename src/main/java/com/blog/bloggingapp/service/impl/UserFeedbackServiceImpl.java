package com.blog.bloggingapp.service.impl;

import com.blog.bloggingapp.entity.User;
import com.blog.bloggingapp.entity.UserFeedback;
import com.blog.bloggingapp.repository.UserFeedbackRepository;
import com.blog.bloggingapp.service.UserFeedbackService;
import com.blog.bloggingapp.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserFeedbackServiceImpl implements UserFeedbackService {

    private final UserFeedbackRepository userFeedbackRepository;
    private final UserService userService;

    @Override
    public UserFeedback submitFeedback(UserFeedback feedback) {
        // user_id is optional (can be submitted by guests)
        if (feedback.getUser() != null && feedback.getUser().getUserId() != null) {
            User user = userService.getUserById(feedback.getUser().getUserId());
            feedback.setUser(user);
        }
        return userFeedbackRepository.save(feedback);
    }

    @Override
    public UserFeedback getFeedbackById(Integer feedbackId) {
        return userFeedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new EntityNotFoundException("Feedback not found with id: " + feedbackId));
    }

    @Override
    public List<UserFeedback> getAllFeedbacks() {
        return userFeedbackRepository.findAll();
    }

    @Override
    public List<UserFeedback> getFeedbacksByUser(Integer userId) {
        return userFeedbackRepository.findByUserUserId(userId);
    }

    @Override
    public List<UserFeedback> getFeedbacksByEmail(String email) {
        return userFeedbackRepository.findByUserEmail(email);
    }

    @Override
    public void deleteFeedback(Integer feedbackId) {
        getFeedbackById(feedbackId);
        userFeedbackRepository.deleteById(feedbackId);
    }
}
