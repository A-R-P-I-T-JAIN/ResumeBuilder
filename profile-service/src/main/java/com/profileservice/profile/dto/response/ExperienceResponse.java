package com.profileservice.profile.dto.response;

import com.profileservice.profile.entity.EmploymentType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO representing work experience details.
 * When retrieved by ID, includes highlights and skills.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Experience details")
public class ExperienceResponse {

    private UUID id;
    private UUID userId;
    private String company;
    private String role;
    private EmploymentType employmentType;
    private String location;
    private String companyWebsite;
    private String overview;
    private Boolean currentlyWorking;
    private Boolean isPinned;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Populated only on GET /experience/{id}
    private List<ExperienceHighlightResponse> highlights;
    private List<ExperienceSkillResponse> skills;
}
