package com.profileservice.profile.dto.response;

import com.profileservice.profile.entity.ProjectStatus;
import com.profileservice.profile.entity.ProjectType;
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
 * Response DTO for project details.
 * When retrieved by ID, includes highlights and skills.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Project details")
public class ProjectResponse {

    private UUID id;
    private UUID userId;
    private String title;
    private String overview;
    private String githubUrl;
    private String liveUrl;
    private ProjectType projectType;
    private ProjectStatus status;
    private Boolean isPinned;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Populated only on GET /projects/{id}
    private List<ProjectHighlightResponse> highlights;
    private List<ProjectSkillResponse> skills;
}
