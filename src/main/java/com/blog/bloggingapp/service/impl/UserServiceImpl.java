package com.blog.bloggingapp.service.impl;

import com.blog.bloggingapp.entity.User;
import com.blog.bloggingapp.repository.UserRepository;
import com.blog.bloggingapp.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder; 

    @Override
    public User createUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already in use: " + user.getEmail());
        }

         // ✅ Force these values — never trust what frontend sends
        user.setIsApproved(false);
        user.setIsActive(true);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
        
    }

    @Override
    public User getUserById(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found with email: " + email));
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public List<User> getActiveUsers() {
        return userRepository.findByIsActive(true);
    }

    @Override
    public List<User> getPendingApprovalUsers() {
        return userRepository.findByIsApproved(false);
    }

    @Override
    public List<User> getUsersByRole(Integer roleId) {
        return userRepository.findByRoleRoleId(roleId);
    }

    @Override
    public User updateUser(Integer userId, User user) {
        User existing = getUserById(userId);
        existing.setFirstName(user.getFirstName());
        existing.setLastName(user.getLastName());
        existing.setGender(user.getGender());
        existing.setDateOfBirth(user.getDateOfBirth());
        existing.setUserImage(user.getUserImage());
        existing.setAddress(user.getAddress());
        if (user.getRole() != null) {
            existing.setRole(user.getRole());
        }
        return userRepository.save(existing);
    }

    @Override
    public User approveUser(Integer userId) {
        User user = getUserById(userId);
        user.setIsApproved(true);
        return userRepository.save(user);
    }

    @Override
    public User toggleUserStatus(Integer userId) {
        User user = getUserById(userId);
        user.setIsActive(!user.getIsActive());
        return userRepository.save(user);
    }

    @Override
    public void deleteUser(Integer userId) {
        getUserById(userId);
        userRepository.deleteById(userId);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public User login(String email, String password) {
        User user = getUserByEmail(email);

        // ✅ BCrypt compare — plain password vs hashed password in DB
            if (!passwordEncoder.matches(password, user.getPassword())) {
                throw new IllegalArgumentException("Invalid password");
            }
            if (!user.getIsApproved()) {
                throw new IllegalStateException("Your account is pending admin approval");
            }
            if (!user.getIsActive()) {
                throw new IllegalStateException("Your account has been deactivated");
            }

        return user;
    }


}
