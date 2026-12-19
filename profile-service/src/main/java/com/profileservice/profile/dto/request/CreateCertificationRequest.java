package com.profileservice.profile.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDate;

/**
 * Request DTO for creating a professional certification.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for creating a certification")
public class CreateCertificationRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 150, message = "Name must not exceed 150 characters")
    @Schema(description = "Certification name", example = "AWS Certified Solutions Architect – Associate")
    private String name;

    @NotBlank(message = "Issuer is required")
    @Size(max = 150, message = "Issuer must not exceed 150 characters")
    @Schema(description = "Certifying body", example = "Amazon Web Services")
    private String issuer;

    @Schema(description = "Credential ID / License ID", example = "AWS-1234567")
    private String credentialId;

    @URL(message = "Credential URL must be a valid URL")
    @Schema(description = "Credential link", example = "https://aws.amazon.com/verify/123")
    private String credentialUrl;

    @URL(message = "Verification URL must be a valid URL")
    @Schema(description = "Certification verification page link", example = "https://aws.amazon.com/verify/123")
    private String verificationUrl;

    @Schema(description = "Whether the certification expires", example = "true")
    private Boolean doesExpire;

    @Schema(description = "Issue date", example = "2023-05-15")
    private LocalDate issueDate;

    @Schema(description = "Expiry date (required if doesExpire is true, must be null if false)",
            example = "2026-05-15")
    private LocalDate expiryDate;

    @Schema(description = "Whether this record should be pinned first", example = "false")
    private Boolean isPinned;
}
