package com.resumebuilder.auth.constant;

/**
 * Application-wide constants to avoid hardcoded strings.
 */
public final class AppConstants {

    private AppConstants() {
        // Prevent instantiation
    }

    // API Paths
    public static final String API_BASE_PATH = "/api/auth/v1";
    public static final String SIGNUP_PATH = "/signup";
    public static final String LOGIN_PATH = "/login";
    public static final String ME_PATH = "/me";
    public static final String VALIDATE_PATH = "/validate";

    // JWT Claims
    public static final String JWT_CLAIM_USER_ID = "userId";
    public static final String JWT_CLAIM_EMAIL = "email";
    public static final String JWT_CLAIM_ROLE = "role";

    // Headers
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";

    // Token Type
    public static final String TOKEN_TYPE_BEARER = "Bearer";

    // Messages — Auth
    public static final String SIGNUP_SUCCESS = "User registered successfully";
    public static final String LOGIN_SUCCESS = "Login successful";
    public static final String USER_RETRIEVED = "User details retrieved successfully";
    public static final String TOKEN_VALID = "Token is valid";

    // Messages — Errors
    public static final String DUPLICATE_EMAIL = "An account with this email already exists";
    public static final String USER_NOT_FOUND = "User not found";
    public static final String INVALID_CREDENTIALS = "Invalid email or password";
    public static final String UNAUTHORIZED_ACCESS = "Unauthorized: Authentication is required to access this resource";
    public static final String INTERNAL_SERVER_ERROR = "An unexpected error occurred. Please try again later";
    public static final String VALIDATION_FAILED = "Validation failed";
    public static final String TOKEN_EXPIRED = "JWT token has expired";
    public static final String TOKEN_INVALID = "Invalid JWT token";
    public static final String TOKEN_UNSUPPORTED = "Unsupported JWT token";
}
