package com.sentiment.dashboard.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.sentiment.dashboard.enums.Role;
import com.sentiment.dashboard.model.User;
import com.sentiment.dashboard.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public boolean isEmailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public boolean isUserIdExists(String userId) {
        return userRepository.existsByUserId(userId);
    }

    public User registerUser(User user) {

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        user.setRole(Role.CLIENT);

        user.setProvider("LOCAL");

        user.setActive(true);

        user.setEmailVerified(false);

        user.setProfileComplete(false);

        user.setFirstLogin(false);

        user.setCreatedAt(LocalDateTime.now());

        user.setUpdatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    // Used for Google Sign-In users: password is already a placeholder
    // (not user supplied), so it should NOT be re-encoded here, and the
    // role/flags are already set by the caller.
    public User saveGoogleUser(User user) {
        return userRepository.save(user);
    }

    public void updatePassword(String email, String newPassword) {

        User user = findByEmail(email);

        user.setPassword(passwordEncoder.encode(newPassword));

        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);
    }
}