package com.profileservice.profile.constant;

/**
 * Application-wide constants to avoid hardcoded strings.
 */
public final class AppConstants {

    private AppConstants() {
        // Prevent instantiation
    }

    // API Paths
    public static final String PROFILE_BASE_PATH = "/api/profile/v1";
    public static final String ME_PATH = "/me";
    public static final String EDUCATION_PATH = "/education";
    public static final String EDUCATION_ID_PATH = "/education/{id}";

    // JWT Claims
    public static final String JWT_CLAIM_USER_ID = "userId";
    public static final String JWT_CLAIM_EMAIL = "email";

    // Messages — Profile
    public static final String PROFILE_RETRIEVED = "Profile retrieved successfully";
    public static final String PROFILE_UPDATED = "Profile updated successfully";
    public static final String PROFILE_NOT_FOUND = "User profile not found";
    public static final String PROFILE_CREATED = "User profile created successfully";
    public static final String DUPLICATE_PROFILE = "Profile already exists for this user";

    // Messages — Education
    public static final String EDUCATION_LIST_RETRIEVED = "Education records retrieved successfully";
    public static final String EDUCATION_CREATED = "Education record created successfully";
    public static final String EDUCATION_UPDATED = "Education record updated successfully";
    public static final String EDUCATION_DELETED = "Education record deleted successfully";
    public static final String EDUCATION_NOT_FOUND = "Education record not found";

    // Messages — Errors
    public static final String UNAUTHORIZED_ACCESS = "You are not authorized to access this resource";
    public static final String VALIDATION_FAILED = "Validation failed";
    public static final String INTERNAL_SERVER_ERROR = "An unexpected error occurred. Please try again later";
    public static final String AUTHENTICATION_REQUIRED = "Authentication is required to access this resource";
    public static final String INVALID_TOKEN = "Invalid or expired authentication token";

    // API Paths — Skills
    public static final String SKILL_CATEGORIES_PATH = "/skill-categories";
    public static final String SKILLS_PATH = "/skills";
    public static final String SKILLS_ID_PATH = "/skills/{id}";
    public static final String MY_SKILLS_PATH = "/my-skills";
    public static final String MY_SKILLS_ID_PATH = "/my-skills/{id}";

    // Messages — Skill Categories
    public static final String SKILL_CATEGORIES_RETRIEVED = "Skill categories retrieved successfully";

    // Messages — Skills
    public static final String SKILLS_RETRIEVED = "Skills retrieved successfully";
    public static final String SKILL_RETRIEVED = "Skill details retrieved successfully";
    public static final String SKILL_NOT_FOUND = "Skill not found";

    // Messages — User Skills
    public static final String USER_SKILLS_RETRIEVED = "User skills retrieved successfully";
    public static final String USER_SKILL_ADDED = "Skill added to your profile successfully";
    public static final String USER_SKILL_UPDATED = "User skill updated successfully";
    public static final String USER_SKILL_DELETED = "Skill removed from your profile successfully";
    public static final String USER_SKILL_NOT_FOUND = "User skill not found";
    public static final String DUPLICATE_USER_SKILL = "This skill is already added to your profile";
    public static final String SKILL_CATEGORY_NOT_FOUND = "Skill category not found";

    // API Paths — Projects
    public static final String PROJECTS_PATH = "/projects";
    public static final String PROJECTS_ID_PATH = "/projects/{id}";
    public static final String PROJECT_HIGHLIGHTS_PATH = "/projects/{projectId}/highlights";
    public static final String PROJECT_HIGHLIGHT_ID_PATH = "/projects/highlights/{highlightId}";
    public static final String PROJECT_SKILLS_PATH = "/projects/{projectId}/skills";
    public static final String PROJECT_SKILL_DELETE_PATH = "/projects/{projectId}/skills/{skillId}";

    // Messages — Projects
    public static final String PROJECTS_RETRIEVED = "Projects retrieved successfully";
    public static final String PROJECT_RETRIEVED = "Project details retrieved successfully";
    public static final String PROJECT_CREATED = "Project created successfully";
    public static final String PROJECT_UPDATED = "Project updated successfully";
    public static final String PROJECT_DELETED = "Project deleted successfully";
    public static final String PROJECT_NOT_FOUND = "Project not found";

    // Messages — Project Highlights
    public static final String HIGHLIGHTS_RETRIEVED = "Project highlights retrieved successfully";
    public static final String HIGHLIGHT_CREATED = "Highlight added successfully";
    public static final String HIGHLIGHT_UPDATED = "Highlight updated successfully";
    public static final String HIGHLIGHT_DELETED = "Highlight deleted successfully";
    public static final String HIGHLIGHT_NOT_FOUND = "Highlight not found";

    // Messages — Project Skills
    public static final String PROJECT_SKILLS_RETRIEVED = "Project skills retrieved successfully";
    public static final String PROJECT_SKILL_ADDED = "Skill attached to project successfully";
    public static final String PROJECT_SKILL_REMOVED = "Skill removed from project successfully";
    public static final String PROJECT_SKILL_NOT_FOUND = "Project skill mapping not found";
    public static final String DUPLICATE_PROJECT_SKILL = "This skill is already attached to this project";

    // Validation — Projects
    public static final String START_DATE_AFTER_END_DATE = "Start date cannot be after end date";

    // API Paths — Experience
    public static final String EXPERIENCE_PATH = "/experience";
    public static final String EXPERIENCE_ID_PATH = "/experience/{id}";
    public static final String EXPERIENCE_HIGHLIGHTS_PATH = "/experience/{experienceId}/highlights";
    public static final String EXPERIENCE_HIGHLIGHT_ID_PATH = "/experience/highlights/{highlightId}";
    public static final String EXPERIENCE_SKILLS_PATH = "/experience/{experienceId}/skills";
    public static final String EXPERIENCE_SKILL_DELETE_PATH = "/experience/{experienceId}/skills/{skillId}";

    // Messages — Experience
    public static final String EXPERIENCE_LIST_RETRIEVED = "Experience records retrieved successfully";
    public static final String EXPERIENCE_RETRIEVED = "Experience details retrieved successfully";
    public static final String EXPERIENCE_CREATED = "Experience record created successfully";
    public static final String EXPERIENCE_UPDATED = "Experience record updated successfully";
    public static final String EXPERIENCE_DELETED = "Experience record deleted successfully";
    public static final String EXPERIENCE_NOT_FOUND = "Experience record not found";

    // Messages — Experience Highlights
    public static final String EXPERIENCE_HIGHLIGHTS_RETRIEVED = "Experience highlights retrieved successfully";
    public static final String EXPERIENCE_HIGHLIGHT_CREATED = "Highlight added successfully";
    public static final String EXPERIENCE_HIGHLIGHT_UPDATED = "Highlight updated successfully";
    public static final String EXPERIENCE_HIGHLIGHT_DELETED = "Highlight deleted successfully";
    public static final String EXPERIENCE_HIGHLIGHT_NOT_FOUND = "Highlight not found";

    // Messages — Experience Skills
    public static final String EXPERIENCE_SKILLS_RETRIEVED = "Experience skills retrieved successfully";
    public static final String EXPERIENCE_SKILL_ADDED = "Skill attached to experience successfully";
    public static final String EXPERIENCE_SKILL_REMOVED = "Skill removed from experience successfully";
    public static final String EXPERIENCE_SKILL_NOT_FOUND = "Experience skill mapping not found";
    public static final String DUPLICATE_EXPERIENCE_SKILL = "This skill is already attached to this experience";

    // Validation — Experience
    public static final String END_DATE_REQUIRED = "End date is required when not currently working";
    public static final String END_DATE_MUST_BE_NULL = "End date must be null when currently working";

    // API Paths — Achievements
    public static final String ACHIEVEMENTS_PATH = "/achievements";
    public static final String ACHIEVEMENTS_ID_PATH = "/achievements/{id}";

    // API Paths — Certifications
    public static final String CERTIFICATIONS_PATH = "/certifications";
    public static final String CERTIFICATIONS_ID_PATH = "/certifications/{id}";

    // Messages — Achievements
    public static final String ACHIEVEMENTS_RETRIEVED = "Achievements retrieved successfully";
    public static final String ACHIEVEMENT_RETRIEVED = "Achievement details retrieved successfully";
    public static final String ACHIEVEMENT_CREATED = "Achievement created successfully";
    public static final String ACHIEVEMENT_UPDATED = "Achievement updated successfully";
    public static final String ACHIEVEMENT_DELETED = "Achievement deleted successfully";
    public static final String ACHIEVEMENT_NOT_FOUND = "Achievement not found";

    // Messages — Certifications
    public static final String CERTIFICATIONS_RETRIEVED = "Certifications retrieved successfully";
    public static final String CERTIFICATION_RETRIEVED = "Certification details retrieved successfully";
    public static final String CERTIFICATION_CREATED = "Certification created successfully";
    public static final String CERTIFICATION_UPDATED = "Certification updated successfully";
    public static final String CERTIFICATION_DELETED = "Certification deleted successfully";
    public static final String CERTIFICATION_NOT_FOUND = "Certification not found";

    // Validation — Achievements & Certifications
    public static final String ACHIEVEMENT_DATE_FUTURE = "Achievement date cannot be in the future";
    public static final String ISSUE_DATE_AFTER_EXPIRY = "Issue date cannot be after expiry date";
    public static final String EXPIRY_DATE_REQUIRED = "Expiry date is required when certification expires";
    public static final String EXPIRY_DATE_MUST_BE_NULL = "Expiry date must be null when certification does not expire";
}


