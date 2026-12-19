package com.profileservice.profile.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for user profile details.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "User profile details")
public class UserProfileResponse {

    private UUID id;
    private UUID userId;
    private String displayName;
    private String headline;
    private String phone;
    private String city;
    private String state;
    private String country;
    private String linkedinUrl;
    private String githubUrl;
    private String portfolioUrl;
    private String leetcodeUrl;
    private String codeforcesUrl;
    private String codechefUrl;
    private String hackerrankUrl;
    private String atcoderUrl;
    private String geeksforgeeksUrl;
    private String profileImageUrl;
    private String summary;
    private Boolean onboardingCompleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
