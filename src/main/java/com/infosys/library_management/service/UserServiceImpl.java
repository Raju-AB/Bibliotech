package com.infosys.library_management.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.infosys.library_management.dto.User;
import com.infosys.library_management.exception.DuplicateResourceException;
import com.infosys.library_management.exception.ResourceNotFoundException;
import com.infosys.library_management.repository.UserRepository;

/**
 * Concrete implementation of IUserService.
 * Handles user CRUD with password encoding and duplicate checks.
 */
@Service
public class UserServiceImpl implements IUserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public User createUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new DuplicateResourceException(
                    "Username '" + user.getUsername() + "' is already taken.");
        }
        if (user.getEmail() != null && !user.getEmail().isBlank()
                && userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateResourceException(
                    "Email '" + user.getEmail() + "' is already registered.");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Override
    public User updateUser(int id, User updatedUser) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        // Update fields if provided
        if (updatedUser.getName() != null) existing.setName(updatedUser.getName());
        if (updatedUser.getEmail() != null) {
            // Check email uniqueness if changed
            if (!updatedUser.getEmail().equals(existing.getEmail())
                    && userRepository.existsByEmail(updatedUser.getEmail())) {
                throw new DuplicateResourceException(
                        "Email '" + updatedUser.getEmail() + "' is already registered.");
            }
            existing.setEmail(updatedUser.getEmail());
        }
        if (updatedUser.getPhone() != null) existing.setPhone(updatedUser.getPhone());
        if (updatedUser.getAddress() != null) existing.setAddress(updatedUser.getAddress());
        if (updatedUser.getRole() != null) existing.setRole(updatedUser.getRole());
        if (updatedUser.getStatus() != null) existing.setStatus(updatedUser.getStatus());

        // Only re-encode password if a new one is provided
        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
        }

        return userRepository.save(existing);
    }

    @Override
    public String deleteUser(int id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
        return "User with id " + id + " deleted successfully!";
    }

    @Override
    public Optional<User> findById(int id) {
        return Optional.of(userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id)));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }
}
