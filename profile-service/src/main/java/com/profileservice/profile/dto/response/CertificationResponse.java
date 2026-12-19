package com.profileservice.profile.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO representing a certification record.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Certification details")
public class CertificationResponse {

    private UUID id;
    private UUID userId;
    private String name;
    private String issuer;
    private String credentialId;
    private String credentialUrl;
    private String verificationUrl;
    private Boolean doesExpire;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private Boolean isPinned;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
