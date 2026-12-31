package com.travelplanner.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.travelplanner.entity.User;
import com.travelplanner.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    // Constructor Dependency Injection

    public UserController(UserService userService) {

        this.userService = userService;
    }

    // 1. Create User

    @PostMapping
    public ResponseEntity<User> createUser(
            @Valid @RequestBody User user) {

        User savedUser = userService.createUser(user);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedUser);
    }

    // 2. Get All Users

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {

        List<User> users = userService.getAllUsers();

        return ResponseEntity.ok(users);
    }

    // 3. Get User By ID

    @GetMapping("/{userId}")
    public ResponseEntity<User> getUserById(
            @PathVariable("userId") Integer userId) {

        User user = userService.getUserById(userId);

        return ResponseEntity.ok(user);
    }

    // 4. Get User By Email

    @GetMapping("/email")
    public ResponseEntity<User> getUserByEmail(
            @RequestParam("email") String email) {

        User user = userService.getUserByEmail(email);

        return ResponseEntity.ok(user);
    }
}