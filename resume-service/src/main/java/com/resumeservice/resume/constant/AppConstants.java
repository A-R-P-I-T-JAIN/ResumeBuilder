package com.resumeservice.resume.constant;

/**
 * Application-wide constants for Resume Service.
 */
public final class AppConstants {

    private AppConstants() {
        // Prevent instantiation
    }

    // API Paths
    public static final String RESUME_BASE_PATH = "/api/resume/v1";
    public static final String ID_PATH = "/{id}";

    // JWT Claims
    public static final String JWT_CLAIM_USER_ID = "userId";
    public static final String JWT_CLAIM_EMAIL = "email";
    public static final String JWT_CLAIM_ROLE = "role";

    // Messages — Resumes
    public static final String RESUMES_RETRIEVED = "Resumes retrieved successfully";
    public static final String RESUME_RETRIEVED = "Resume details retrieved successfully";
    public static final String RESUME_CREATED = "Resume created successfully";
    public static final String RESUME_UPDATED = "Resume updated successfully";
    public static final String RESUME_ARCHIVED = "Resume archived successfully";
    public static final String RESUME_NOT_FOUND = "Resume not found";
    public static final String TEMPLATE_NOT_FOUND = "Resume template not found";

    // Messages — Errors
    public static final String UNAUTHORIZED_ACCESS = "You are not authorized to access this resource";
    public static final String VALIDATION_FAILED = "Validation failed";
    public static final String INTERNAL_SERVER_ERROR = "An unexpected error occurred. Please try again later";
    public static final String AUTHENTICATION_REQUIRED = "Authentication is required to access this resource";
    public static final String INVALID_TOKEN = "Invalid or expired authentication token";
    public static final String TEMPLATE_INACTIVE = "Selected template is currently inactive";
}
