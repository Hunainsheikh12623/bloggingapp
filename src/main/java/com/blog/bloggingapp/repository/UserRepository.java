package com.blog.bloggingapp.repository;

import com.blog.bloggingapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByIsActive(Boolean isActive);
    List<User> findByIsApproved(Boolean isApproved);
    List<User> findByRoleRoleId(Integer roleId);
}
