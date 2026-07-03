package com.infosys.library_management.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security configuration.
 * Defines stateless JWT-based authentication with role-based route protection.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthFilter;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // ── Public routes ──────────────────────────────────────────
                .requestMatchers("/auth/**").permitAll()
                .requestMatchers("/", "/index.html", "/*.css", "/*.js", "/error", "/uploads/**").permitAll()
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                // ── ADMIN only ─────────────────────────────────────────────
                .requestMatchers(HttpMethod.POST,   "/books/upload-image").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST,   "/books").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,    "/books/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/books/**").hasRole("ADMIN")

                // Category management — ADMIN only for writes
                .requestMatchers(HttpMethod.POST,   "/categories").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,    "/categories/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/categories/**").hasRole("ADMIN")

                // User management — ADMIN only (full CRUD)
                .requestMatchers(HttpMethod.POST,   "/users").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,    "/users/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/users/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET,    "/users/**").hasRole("ADMIN")

                // ── LIBRARIAN only ─────────────────────────────────────────
                .requestMatchers(HttpMethod.POST,   "/borrow/issue").hasRole("LIBRARIAN")
                .requestMatchers(HttpMethod.POST,   "/borrow/return/**").hasRole("LIBRARIAN")

                // ── STUDENT only ───────────────────────────────────────────
                .requestMatchers(HttpMethod.GET,    "/borrow/history").hasRole("STUDENT")

                // ── Shared read access (all authenticated) ─────────────────
                .requestMatchers(HttpMethod.GET,    "/books/**").authenticated()
                .requestMatchers(HttpMethod.GET,    "/categories/**").authenticated()

                // ── Any other request requires authentication ───────────────
                .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
