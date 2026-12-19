package com.resumeservice.resume.dto.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO representing a professional certification.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CertificationDto {

    private UUID id;
    private String name;
    private String issuer;
    private String credentialId;
    private String credentialUrl;
    private String verificationUrl;
    private Boolean doesExpire;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private Boolean isPinned;
}
