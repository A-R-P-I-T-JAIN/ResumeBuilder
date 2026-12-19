package com.resumebuilder.auth.service;

import com.resumebuilder.auth.dto.request.LoginRequest;
import com.resumebuilder.auth.dto.request.SignupRequest;
import com.resumebuilder.auth.dto.response.LoginResponse;
import com.resumebuilder.auth.dto.response.UserResponse;

import java.util.UUID;

/**
 * Authentication service interface.
 * Defines the contract for authentication operations.
 */
public interface AuthService {

    /**
     * Registers a new user with LOCAL provider.
     *
     * @param request the signup request containing user details
     * @return the created user response (without password)
     */
    UserResponse signup(SignupRequest request);

    /**
     * Authenticates a user and generates a JWT access token.
     *
     * @param request the login request containing credentials
     * @return the login response with access token and user details
     */
    LoginResponse login(LoginRequest request);

    /**
     * Retrieves the current authenticated user's details.
     *
     * @param userId the ID of the authenticated user
     * @return the user response
     */
    UserResponse getCurrentUser(UUID userId);
}
