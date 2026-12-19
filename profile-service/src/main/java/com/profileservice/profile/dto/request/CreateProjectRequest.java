package com.profileservice.profile.dto.request;

import com.profileservice.profile.entity.ProjectStatus;
import com.profileservice.profile.entity.ProjectType;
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
 * Request DTO for creating a new project.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for creating a new project")
public class CreateProjectRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 120, message = "Title must not exceed 120 characters")
    @Schema(description = "Project title", example = "Resume Builder Platform")
    private String title;

    @NotBlank(message = "Overview is required")
    @Size(max = 500, message = "Overview must not exceed 500 characters")
    @Schema(description = "Brief project overview", example = "A microservice-based platform for generating professional resumes")
    private String overview;

    @URL(message = "GitHub URL must be a valid URL")
    @Schema(description = "GitHub repository URL", example = "https://github.com/user/resume-builder")
    private String githubUrl;

    @URL(message = "Live URL must be a valid URL")
    @Schema(description = "Live deployment URL", example = "https://resume-builder.app")
    private String liveUrl;

    @Schema(description = "Type of project", example = "PERSONAL")
    private ProjectType projectType;

    @Schema(description = "Current status of the project", example = "IN_PROGRESS")
    private ProjectStatus status;

    @Schema(description = "Whether this project should be pinned", example = "false")
    private Boolean isPinned;

    @Schema(description = "Project start date", example = "2024-01-15")
    private LocalDate startDate;

    @Schema(description = "Project end date", example = "2024-06-30")
    private LocalDate endDate;
}
