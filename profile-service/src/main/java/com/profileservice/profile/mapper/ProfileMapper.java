package com.profileservice.profile.mapper;

import com.profileservice.profile.dto.request.CreateEducationRequest;
import com.profileservice.profile.dto.response.EducationResponse;
import com.profileservice.profile.dto.response.UserProfileResponse;
import com.profileservice.profile.entity.Education;
import com.profileservice.profile.entity.UserProfile;

import java.util.UUID;

/**
 * Mapper utility for converting between entities and DTOs.
 */
public final class ProfileMapper {

    private ProfileMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a UserProfile entity to a UserProfileResponse DTO.
     */
    public static UserProfileResponse toProfileResponse(UserProfile profile) {
        return UserProfileResponse.builder()
                .id(profile.getId())
                .userId(profile.getUserId())
                .displayName(profile.getDisplayName())
                .headline(profile.getHeadline())
                .phone(profile.getPhone())
                .city(profile.getCity())
                .state(profile.getState())
                .country(profile.getCountry())
                .linkedinUrl(profile.getLinkedinUrl())
                .githubUrl(profile.getGithubUrl())
                .portfolioUrl(profile.getPortfolioUrl())
                .leetcodeUrl(profile.getLeetcodeUrl())
                .codeforcesUrl(profile.getCodeforcesUrl())
                .codechefUrl(profile.getCodechefUrl())
                .hackerrankUrl(profile.getHackerrankUrl())
                .atcoderUrl(profile.getAtcoderUrl())
                .geeksforgeeksUrl(profile.getGeeksforgeeksUrl())
                .profileImageUrl(profile.getProfileImageUrl())
                .summary(profile.getSummary())
                .onboardingCompleted(profile.getOnboardingCompleted())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }

    /**
     * Converts an Education entity to an EducationResponse DTO.
     */
    public static EducationResponse toEducationResponse(Education education) {
        return EducationResponse.builder()
                .id(education.getId())
                .userId(education.getUserId())
                .institution(education.getInstitution())
                .degree(education.getDegree())
                .specialization(education.getSpecialization())
                .cgpa(education.getCgpa())
                .startDate(education.getStartDate())
                .endDate(education.getEndDate())
                .currentlyStudying(education.getCurrentlyStudying())
                .createdAt(education.getCreatedAt())
                .updatedAt(education.getUpdatedAt())
                .build();
    }

    /**
     * Converts a CreateEducationRequest DTO to an Education entity.
     */
    public static Education toEducationEntity(CreateEducationRequest request, UUID userId) {
        return Education.builder()
                .userId(userId)
                .institution(request.getInstitution())
                .degree(request.getDegree())
                .specialization(request.getSpecialization())
                .cgpa(request.getCgpa())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .currentlyStudying(request.getCurrentlyStudying() != null
                        ? request.getCurrentlyStudying() : false)
                .build();
    }
}
