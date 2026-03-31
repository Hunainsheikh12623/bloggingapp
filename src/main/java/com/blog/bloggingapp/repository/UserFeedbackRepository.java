package com.blog.bloggingapp.repository;

import com.blog.bloggingapp.entity.UserFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserFeedbackRepository extends JpaRepository<UserFeedback, Integer> {
    List<UserFeedback> findByUserUserId(Integer userId);
    List<UserFeedback> findByUserEmail(String email);
}
