package com.resumeservice.resume.dto.llm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * DTO representing selected certification details inside ResumeContent.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SelectedCertification {

    private String name;
    private String issuer;
    private String credentialId;
    private LocalDate issueDate;
    private LocalDate expiryDate;
}
