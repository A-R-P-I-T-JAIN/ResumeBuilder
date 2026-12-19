package com.profileservice.profile.dto.request;

import com.profileservice.profile.entity.ProjectStatus;
import com.profileservice.profile.entity.ProjectType;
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
 * Request DTO for partial project updates (PATCH).
 * All fields are optional — only non-null fields will be updated.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for updating a project. All fields are optional.")
public class UpdateProjectRequest {

    @Size(max = 120, message = "Title must not exceed 120 characters")
    @Schema(description = "Project title", example = "Resume Builder Platform v2")
    private String title;

    @Size(max = 500, message = "Overview must not exceed 500 characters")
    @Schema(description = "Brief project overview")
    private String overview;

    @URL(message = "GitHub URL must be a valid URL")
    @Schema(description = "GitHub repository URL")
    private String githubUrl;

    @URL(message = "Live URL must be a valid URL")
    @Schema(description = "Live deployment URL")
    private String liveUrl;

    @Schema(description = "Type of project", example = "PERSONAL")
    private ProjectType projectType;

    @Schema(description = "Current status of the project", example = "COMPLETED")
    private ProjectStatus status;

    @Schema(description = "Whether this project should be pinned", example = "true")
    private Boolean isPinned;

    @Schema(description = "Project start date", example = "2024-01-15")
    private LocalDate startDate;

    @Schema(description = "Project end date", example = "2024-06-30")
    private LocalDate endDate;
}
