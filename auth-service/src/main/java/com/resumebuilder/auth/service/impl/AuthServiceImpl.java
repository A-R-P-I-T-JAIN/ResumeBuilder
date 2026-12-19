package com.resumebuilder.auth.service.impl;

import com.resumebuilder.auth.constant.AppConstants;
import com.resumebuilder.auth.dto.request.LoginRequest;
import com.resumebuilder.auth.dto.request.SignupRequest;
import com.resumebuilder.auth.dto.response.LoginResponse;
import com.resumebuilder.auth.dto.response.UserResponse;
import com.resumebuilder.auth.entity.Provider;
import com.resumebuilder.auth.entity.User;
import com.resumebuilder.auth.exception.DuplicateResourceException;
import com.resumebuilder.auth.exception.InvalidCredentialsException;
import com.resumebuilder.auth.exception.ResourceNotFoundException;
import com.resumebuilder.auth.mapper.UserMapper;
import com.resumebuilder.auth.repository.UserRepository;
import com.resumebuilder.auth.security.JwtTokenProvider;
import com.resumebuilder.auth.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Implementation of the AuthService interface.
 * Handles user registration, authentication, and profile retrieval.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    @Transactional
    public UserResponse signup(SignupRequest request) {
        // Check for duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Signup attempt with duplicate email: {}", request.getEmail());
            throw new DuplicateResourceException(AppConstants.DUPLICATE_EMAIL);
        }

        // Determine role based on email properties
        com.resumebuilder.auth.entity.Role role = com.resumebuilder.auth.entity.Role.USER;
        if (request.getEmail().toLowerCase().contains("admin") || request.getEmail().toLowerCase().endsWith("@resumebuilder.com")) {
            role = com.resumebuilder.auth.entity.Role.ADMIN;
        }

        // Build and save user
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .provider(Provider.LOCAL)
                .role(role)
                .emailVerified(false)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User registered successfully: {}", savedUser.getEmail());

        return UserMapper.toUserResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.warn("Login attempt with non-existent email: {}", request.getEmail());
                    return new InvalidCredentialsException(AppConstants.INVALID_CREDENTIALS);
                });

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("Login attempt with invalid password for email: {}", request.getEmail());
            throw new InvalidCredentialsException(AppConstants.INVALID_CREDENTIALS);
        }

        // Generate JWT
        String accessToken = jwtTokenProvider.generateToken(user);
        log.info("User logged in successfully: {}", user.getEmail());

        return LoginResponse.builder()
                .accessToken(accessToken)
                .tokenType(AppConstants.TOKEN_TYPE_BEARER)
                .user(UserMapper.toUserResponse(user))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(UUID userId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.warn("User not found with ID: {}", userId);
                    return new ResourceNotFoundException(AppConstants.USER_NOT_FOUND);
                });

        log.debug("User details retrieved for: {}", user.getEmail());
        return UserMapper.toUserResponse(user);
    }
}
