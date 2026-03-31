package com.blog.bloggingapp.service;

import com.blog.bloggingapp.entity.User;

import java.util.List;

public interface UserService {
    User createUser(User user);
    User getUserById(Integer userId);
    User getUserByEmail(String email);
    List<User> getAllUsers();
    List<User> getActiveUsers();
    List<User> getPendingApprovalUsers();
    List<User> getUsersByRole(Integer roleId);
    User updateUser(Integer userId, User user);
    User approveUser(Integer userId);
    User toggleUserStatus(Integer userId);
    void deleteUser(Integer userId);
    boolean existsByEmail(String email);
    User login(String email, String password); 
}
