package com.infosys.library_management.service;

import java.util.List;
import java.util.Optional;

import com.infosys.library_management.dto.User;

/**
 * Service interface for User CRUD operations.
 */
public interface IUserService {

    /** Create a new user (password will be encoded). */
    User createUser(User user);

    /** Update an existing user by ID. */
    User updateUser(int id, User user);

    /** Delete a user by ID. */
    String deleteUser(int id);

    /** Find a user by ID. */
    Optional<User> findById(int id);

    /** Find a user by username. */
    Optional<User> findByUsername(String username);

    /** Find all users. */
    List<User> findAll();
}
