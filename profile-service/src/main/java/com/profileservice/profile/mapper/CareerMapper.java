package com.profileservice.profile.mapper;

import com.profileservice.profile.dto.request.CreateAchievementRequest;
import com.profileservice.profile.dto.request.CreateCertificationRequest;
import com.profileservice.profile.dto.response.AchievementResponse;
import com.profileservice.profile.dto.response.CertificationResponse;
import com.profileservice.profile.entity.Achievement;
import com.profileservice.profile.entity.Certification;

import java.util.UUID;

/**
 * Mapper utility for converting between achievement/certification entities and DTOs.
 */
public final class CareerMapper {

    private CareerMapper() {
        // Prevent instantiation
    }

    /**
     * Converts an Achievement entity to an AchievementResponse DTO.
     */
    public static AchievementResponse toAchievementResponse(Achievement achievement) {
        return AchievementResponse.builder()
                .id(achievement.getId())
                .userId(achievement.getUserId())
                .title(achievement.getTitle())
                .description(achievement.getDescription())
                .issuer(achievement.getIssuer())
                .type(achievement.getType())
                .achievementDate(achievement.getAchievementDate())
                .credentialUrl(achievement.getCredentialUrl())
                .isPinned(achievement.getIsPinned())
                .createdAt(achievement.getCreatedAt())
                .updatedAt(achievement.getUpdatedAt())
                .build();
    }

    /**
     * Converts a CreateAchievementRequest DTO to an Achievement entity.
     */
    public static Achievement toAchievementEntity(CreateAchievementRequest request, UUID userId) {
        return Achievement.builder()
                .userId(userId)
                .title(request.getTitle())
                .description(request.getDescription())
                .issuer(request.getIssuer())
                .type(request.getType())
                .achievementDate(request.getAchievementDate())
                .credentialUrl(request.getCredentialUrl())
                .isPinned(request.getIsPinned() != null ? request.getIsPinned() : false)
                .build();
    }

    /**
     * Converts a Certification entity to a CertificationResponse DTO.
     */
    public static CertificationResponse toCertificationResponse(Certification certification) {
        return CertificationResponse.builder()
                .id(certification.getId())
                .userId(certification.getUserId())
                .name(certification.getName())
                .issuer(certification.getIssuer())
                .credentialId(certification.getCredentialId())
                .credentialUrl(certification.getCredentialUrl())
                .verificationUrl(certification.getVerificationUrl())
                .doesExpire(certification.getDoesExpire())
                .issueDate(certification.getIssueDate())
                .expiryDate(certification.getExpiryDate())
                .isPinned(certification.getIsPinned())
                .createdAt(certification.getCreatedAt())
                .updatedAt(certification.getUpdatedAt())
                .build();
    }

    /**
     * Converts a CreateCertificationRequest DTO to a Certification entity.
     */
    public static Certification toCertificationEntity(CreateCertificationRequest request, UUID userId) {
        return Certification.builder()
                .userId(userId)
                .name(request.getName())
                .issuer(request.getIssuer())
                .credentialId(request.getCredentialId())
                .credentialUrl(request.getCredentialUrl())
                .verificationUrl(request.getVerificationUrl())
                .doesExpire(request.getDoesExpire() != null ? request.getDoesExpire() : false)
                .issueDate(request.getIssueDate())
                .expiryDate(request.getExpiryDate())
                .isPinned(request.getIsPinned() != null ? request.getIsPinned() : false)
                .build();
    }
}
