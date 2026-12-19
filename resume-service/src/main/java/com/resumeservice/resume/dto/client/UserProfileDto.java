package com.resumeservice.resume.dto.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * DTO representing user profile details.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileDto {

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
}
