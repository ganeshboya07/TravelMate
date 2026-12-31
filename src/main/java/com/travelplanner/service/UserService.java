package com.travelplanner.service;
import com.travelplanner.exception.DuplicateEmailException;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.travelplanner.entity.User;
import com.travelplanner.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    // Constructor Dependency Injection
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // 1. Create User
    @Transactional
    public User createUser(User user) {

        if (user.getEmail() == null ||
                user.getEmail().isBlank()) {

            throw new IllegalArgumentException(
                    "Email is required");
        }

        String email = user.getEmail().trim();

        if (userRepository.existsByEmail(email)) {

            throw new DuplicateEmailException(
                    "Email already exists");
        }

        User newUser = new User();

        newUser.setName(user.getName());
        newUser.setEmail(email);
        newUser.setPhone(user.getPhone());

        return userRepository.save(newUser);
    }

    // 2. Get All Users
    public List<User> getAllUsers() {

        return userRepository.findAll();
    }

    // 3. Get User By ID
    public User getUserById(Integer userId) {

        return userRepository.findById(userId)
                .orElseThrow(() ->
                    new java.util.NoSuchElementException(
                        "User not found with ID: " + userId
                    )
                );
    }

    // 4. Get User By Email
    public User getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new java.util.NoSuchElementException(
                        "User not found with email: " + email
                    )
                );
    }
}