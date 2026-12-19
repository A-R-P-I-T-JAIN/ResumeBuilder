package com.resumebuilder.auth.controller;

import com.resumebuilder.auth.constant.AppConstants;
import com.resumebuilder.auth.dto.request.LoginRequest;
import com.resumebuilder.auth.dto.request.SignupRequest;
import com.resumebuilder.auth.dto.response.ApiResponse;
import com.resumebuilder.auth.dto.response.LoginResponse;
import com.resumebuilder.auth.dto.response.UserResponse;
import com.resumebuilder.auth.security.JwtTokenProvider;
import com.resumebuilder.auth.service.AuthService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

/**
 * REST controller for authentication endpoints.
 * Handles signup, login, profile retrieval, and token validation.
 */
@RestController
@RequestMapping(AppConstants.API_BASE_PATH)
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthController(AuthService authService, JwtTokenProvider jwtTokenProvider) {
        this.authService = authService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    /**
     * POST /api/auth/v1/signup
     * Registers a new user.
     */
    @PostMapping(AppConstants.SIGNUP_PATH)
    public ResponseEntity<ApiResponse<UserResponse>> signup(
            @Valid @RequestBody SignupRequest request) {

        UserResponse userResponse = authService.signup(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(AppConstants.SIGNUP_SUCCESS, userResponse));
    }

    /**
     * POST /api/auth/v1/login
     * Authenticates a user and returns a JWT access token.
     */
    @PostMapping(AppConstants.LOGIN_PATH)
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse loginResponse = authService.login(request);
        return ResponseEntity
                .ok(ApiResponse.success(AppConstants.LOGIN_SUCCESS, loginResponse));
    }

    /**
     * GET /api/auth/v1/me
     * Returns the current authenticated user's details.
     */
    @GetMapping(AppConstants.ME_PATH)
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(
            @RequestHeader(AppConstants.AUTHORIZATION_HEADER) String authHeader) {

        String token = authHeader.substring(AppConstants.BEARER_PREFIX.length());
        UUID userId = jwtTokenProvider.getUserIdFromToken(token);

        UserResponse userResponse = authService.getCurrentUser(userId);
        return ResponseEntity
                .ok(ApiResponse.success(AppConstants.USER_RETRIEVED, userResponse));
    }

    /**
     * POST /api/auth/v1/validate
     * Validates the JWT token. Will be consumed by Kong API Gateway and other microservices.
     */
    @PostMapping(AppConstants.VALIDATE_PATH)
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> validateToken(
            @RequestHeader(AppConstants.AUTHORIZATION_HEADER) String authHeader) {

        String token = authHeader.substring(AppConstants.BEARER_PREFIX.length());
        boolean isValid = jwtTokenProvider.validateToken(token);

        log.debug("Token validation result: {}", isValid);
        return ResponseEntity
                .ok(ApiResponse.success(AppConstants.TOKEN_VALID, Map.of("valid", isValid)));
    }
}
