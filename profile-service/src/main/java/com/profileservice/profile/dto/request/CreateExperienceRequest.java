package com.profileservice.profile.dto.request;

import com.profileservice.profile.entity.EmploymentType;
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
 * Request DTO for creating a new work experience record.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for creating a new experience record")
public class CreateExperienceRequest {

    @NotBlank(message = "Company is required")
    @Size(max = 120, message = "Company name must not exceed 120 characters")
    @Schema(description = "Company or employer name", example = "Google LLC")
    private String company;

    @NotBlank(message = "Role is required")
    @Size(max = 120, message = "Role must not exceed 120 characters")
    @Schema(description = "Job title / role", example = "Senior Software Engineer")
    private String role;

    @Schema(description = "Employment type", example = "FULL_TIME")
    private EmploymentType employmentType;

    @Schema(description = "Job location", example = "Mountain View, CA")
    private String location;

    @URL(message = "Company Website must be a valid URL")
    @Schema(description = "Company website URL", example = "https://google.com")
    private String companyWebsite;

    @NotBlank(message = "Overview is required")
    @Size(max = 500, message = "Overview must not exceed 500 characters")
    @Schema(description = "Overview of responsibilities and achievements",
            example = "Lead development of cloud scaling services.")
    private String overview;

    @Schema(description = "Whether currently working at this company", example = "false")
    private Boolean currentlyWorking;

    @Schema(description = "Whether this experience should be pinned", example = "false")
    private Boolean isPinned;

    @Schema(description = "Job start date", example = "2021-06-01")
    private LocalDate startDate;

    @Schema(description = "Job end date (required if currentlyWorking is false, must be null if true)",
            example = "2024-03-31")
    private LocalDate endDate;
}
