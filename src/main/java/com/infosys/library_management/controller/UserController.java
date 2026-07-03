package com.infosys.library_management.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.infosys.library_management.dto.RegisterRequest;
import com.infosys.library_management.dto.User;
import com.infosys.library_management.dto.payload.UserDTO;
import org.modelmapper.ModelMapper;
import com.infosys.library_management.service.IUserService;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

/**
 * Admin-only User Management endpoints.
 *   POST   /users       — Create a new user
 *   PUT    /users/{id}  — Update an existing user
 *   DELETE /users/{id}  — Delete a user
 *   GET    /users/{id}  — Find a user by ID
 *   GET    /users/all   — Find all users
 */
@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private IUserService userService;

    @Autowired
    private ModelMapper modelMapper;

    /**
     * Create a new user (Admin only).
     * POST /users
     */
    @PostMapping
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody User user) {
        User createdUser = userService.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(modelMapper.map(createdUser, UserDTO.class));
    }

    /**
     * Update an existing user (Admin only).
     * PUT /users/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(
            @PathVariable int id,
            @RequestBody User user) {
        User updated = userService.updateUser(id, user);
        return ResponseEntity.ok(modelMapper.map(updated, UserDTO.class));
    }

    /**
     * Delete a user (Admin only).
     * DELETE /users/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable int id) {
        String message = userService.deleteUser(id);
        return ResponseEntity.ok(message);
    }

    /**
     * Find a user by ID (Admin only).
     * GET /users/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> findById(@PathVariable int id) {
        return userService.findById(id)
                .map(u -> modelMapper.map(u, UserDTO.class))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Find all users (Admin only).
     * GET /users/all
     */
    @GetMapping("/all")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<UserDTO> users = userService.findAll().stream()
                .map(u -> modelMapper.map(u, UserDTO.class))
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }
}
