package com.profileservice.profile.dto.request;

import com.profileservice.profile.entity.EmploymentType;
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
 * Request DTO for partially updating an experience record.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for updating an experience record. All fields are optional.")
public class UpdateExperienceRequest {

    @Size(max = 120, message = "Company name must not exceed 120 characters")
    @Schema(description = "Company or employer name")
    private String company;

    @Size(max = 120, message = "Role must not exceed 120 characters")
    @Schema(description = "Job title / role")
    private String role;

    @Schema(description = "Employment type")
    private EmploymentType employmentType;

    @Schema(description = "Job location")
    private String location;

    @URL(message = "Company Website must be a valid URL")
    @Schema(description = "Company website URL")
    private String companyWebsite;

    @Size(max = 500, message = "Overview must not exceed 500 characters")
    @Schema(description = "Overview of responsibilities and achievements")
    private String overview;

    @Schema(description = "Whether currently working at this company")
    private Boolean currentlyWorking;

    @Schema(description = "Whether this experience should be pinned")
    private Boolean isPinned;

    @Schema(description = "Job start date")
    private LocalDate startDate;

    @Schema(description = "Job end date")
    private LocalDate endDate;
}
