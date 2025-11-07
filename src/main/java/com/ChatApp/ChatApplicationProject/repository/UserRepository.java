package com.ChatApp.ChatApplicationProject.repository;


import com.ChatApp.ChatApplicationProject.entity.User;
import com.ChatApp.ChatApplicationProject.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    boolean existsByUsername(String username);
    Optional<User> findByUsername(String username);
    List<User> findByStatus(UserStatus status);
    List<User> findByFullNameContainingIgnoreCase(String fullName);
    User findUserById(String id);
}
