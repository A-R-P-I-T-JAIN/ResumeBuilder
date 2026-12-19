package com.profileservice.profile.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDate;

/**
 * Request DTO for partially updating a professional certification.
 * All fields are optional.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for updating a certification. All fields are optional.")
public class UpdateCertificationRequest {

    @Size(max = 150, message = "Name must not exceed 150 characters")
    @Schema(description = "Certification name")
    private String name;

    @Size(max = 150, message = "Issuer must not exceed 150 characters")
    @Schema(description = "Certifying body")
    private String issuer;

    @Schema(description = "Credential ID / License ID")
    private String credentialId;

    @URL(message = "Credential URL must be a valid URL")
    @Schema(description = "Credential link")
    private String credentialUrl;

    @URL(message = "Verification URL must be a valid URL")
    @Schema(description = "Certification verification page link")
    private String verificationUrl;

    @Schema(description = "Whether the certification expires")
    private Boolean doesExpire;

    @Schema(description = "Issue date")
    private LocalDate issueDate;

    @Schema(description = "Expiry date")
    private LocalDate expiryDate;

    @Schema(description = "Whether this record should be pinned first")
    private Boolean isPinned;
}
