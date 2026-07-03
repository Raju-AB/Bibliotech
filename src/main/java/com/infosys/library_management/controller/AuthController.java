package com.infosys.library_management.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.infosys.library_management.dto.AuthResponse;
import com.infosys.library_management.dto.LoginRequest;
import com.infosys.library_management.dto.RegisterRequest;
import com.infosys.library_management.dto.User;
import com.infosys.library_management.service.IUserService;
import com.infosys.library_management.security.CustomUserDetailsService;
import com.infosys.library_management.security.JwtService;

import jakarta.validation.Valid;

/**
 * Handles public authentication endpoints:
 *   POST /auth/register — Register a new user
 *   POST /auth/login    — Login and receive JWT token
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private CustomUserDetailsService userDetailsService;
    @Autowired private IUserService userService;
    @Autowired private JwtService jwtService;

    // ─── REGISTER ─────────────────────────────────────────────────────────────

    /**
     * Register a new user (any role).
     * POST /auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setRole(request.getRole());
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());

        userService.createUser(user);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("User '" + request.getUsername() + "' registered successfully as " + request.getRole() + ".");
    }

    // ─── LOGIN ────────────────────────────────────────────────────────────────

    /**
     * Login and receive a JWT token.
     * POST /auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid username or password.");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        String token = jwtService.generateToken(userDetails);

        // Extract role (strip ROLE_ prefix)
        String role = userDetails.getAuthorities().iterator().next()
                .getAuthority().replace("ROLE_", "");

        return ResponseEntity.ok(new AuthResponse(token, request.getUsername(), role));
    }
}
