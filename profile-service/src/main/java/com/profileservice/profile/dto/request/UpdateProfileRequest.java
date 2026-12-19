package com.profileservice.profile.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

/**
 * Request DTO for partial profile updates (PATCH).
 * All fields are optional — only non-null fields will be updated.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for updating user profile. All fields are optional.")
public class UpdateProfileRequest {

    @Size(min = 2, message = "Display name must be at least 2 characters long")
    @Schema(description = "User's display name", example = "Jane Doe")
    private String displayName;

    @Size(max = 120, message = "Headline must not exceed 120 characters")
    @Schema(description = "Professional headline", example = "Senior Software Engineer at Google")
    private String headline;

    @Schema(description = "Phone number", example = "+91-9876543210")
    private String phone;

    @Schema(description = "City", example = "Bangalore")
    private String city;

    @Schema(description = "State", example = "Karnataka")
    private String state;

    @Schema(description = "Country", example = "India")
    private String country;

    @URL(message = "LinkedIn URL must be a valid URL")
    @Schema(description = "LinkedIn profile URL", example = "https://linkedin.com/in/janedoe")
    private String linkedinUrl;

    @URL(message = "GitHub URL must be a valid URL")
    @Schema(description = "GitHub profile URL", example = "https://github.com/janedoe")
    private String githubUrl;

    @URL(message = "Portfolio URL must be a valid URL")
    @Schema(description = "Portfolio website URL", example = "https://janedoe.dev")
    private String portfolioUrl;

    @URL(message = "LeetCode URL must be a valid URL")
    @Schema(description = "LeetCode profile URL", example = "https://leetcode.com/janedoe")
    private String leetcodeUrl;

    @URL(message = "Codeforces URL must be a valid URL")
    @Schema(description = "Codeforces profile URL", example = "https://codeforces.com/profile/janedoe")
    private String codeforcesUrl;

    @URL(message = "CodeChef URL must be a valid URL")
    @Schema(description = "CodeChef profile URL", example = "https://codechef.com/users/janedoe")
    private String codechefUrl;

    @URL(message = "HackerRank URL must be a valid URL")
    @Schema(description = "HackerRank profile URL", example = "https://hackerrank.com/janedoe")
    private String hackerrankUrl;

    @URL(message = "AtCoder URL must be a valid URL")
    @Schema(description = "AtCoder profile URL", example = "https://atcoder.jp/users/janedoe")
    private String atcoderUrl;

    @URL(message = "GeeksforGeeks URL must be a valid URL")
    @Schema(description = "GeeksforGeeks profile URL", example = "https://geeksforgeeks.org/user/janedoe")
    private String geeksforgeeksUrl;

    @URL(message = "Profile image URL must be a valid URL")
    @Schema(description = "Profile image URL", example = "https://cdn.example.com/images/janedoe.jpg")
    private String profileImageUrl;

    @Schema(description = "Professional summary")
    private String summary;

    @Schema(description = "Whether onboarding is completed")
    private Boolean onboardingCompleted;
}
