package com.profileservice.profile.mapper;

import com.profileservice.profile.dto.request.CreateProjectRequest;
import com.profileservice.profile.dto.response.ProjectHighlightResponse;
import com.profileservice.profile.dto.response.ProjectResponse;
import com.profileservice.profile.dto.response.ProjectSkillResponse;
import com.profileservice.profile.entity.Project;
import com.profileservice.profile.entity.ProjectHighlight;
import com.profileservice.profile.entity.ProjectSkill;

import java.util.List;
import java.util.UUID;

/**
 * Mapper utility for converting between project entities and DTOs.
 */
public final class ProjectMapper {

    private ProjectMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a Project entity to a ProjectResponse DTO (without highlights/skills).
     */
    public static ProjectResponse toProjectResponse(Project project) {
        return ProjectResponse.builder()
                .id(project.getId())
                .userId(project.getUserId())
                .title(project.getTitle())
                .overview(project.getOverview())
                .githubUrl(project.getGithubUrl())
                .liveUrl(project.getLiveUrl())
                .projectType(project.getProjectType())
                .status(project.getStatus())
                .isPinned(project.getIsPinned())
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }

    /**
     * Converts a Project entity to a full ProjectResponse DTO (with highlights and skills).
     */
    public static ProjectResponse toProjectDetailResponse(Project project,
                                                           List<ProjectHighlightResponse> highlights,
                                                           List<ProjectSkillResponse> skills) {
        ProjectResponse response = toProjectResponse(project);
        response.setHighlights(highlights);
        response.setSkills(skills);
        return response;
    }

    /**
     * Converts a CreateProjectRequest DTO to a Project entity.
     */
    public static Project toProjectEntity(CreateProjectRequest request, UUID userId) {
        return Project.builder()
                .userId(userId)
                .title(request.getTitle())
                .overview(request.getOverview())
                .githubUrl(request.getGithubUrl())
                .liveUrl(request.getLiveUrl())
                .projectType(request.getProjectType())
                .status(request.getStatus())
                .isPinned(request.getIsPinned() != null ? request.getIsPinned() : false)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .build();
    }

    /**
     * Converts a ProjectHighlight entity to a ProjectHighlightResponse DTO.
     */
    public static ProjectHighlightResponse toHighlightResponse(ProjectHighlight highlight) {
        return ProjectHighlightResponse.builder()
                .id(highlight.getId())
                .projectId(highlight.getProjectId())
                .description(highlight.getDescription())
                .displayOrder(highlight.getDisplayOrder())
                .createdAt(highlight.getCreatedAt())
                .updatedAt(highlight.getUpdatedAt())
                .build();
    }

    /**
     * Converts a ProjectSkill entity to a ProjectSkillResponse DTO.
     */
    public static ProjectSkillResponse toProjectSkillResponse(ProjectSkill projectSkill) {
        ProjectSkillResponse.ProjectSkillResponseBuilder builder = ProjectSkillResponse.builder()
                .id(projectSkill.getId())
                .projectId(projectSkill.getProjectId())
                .skillId(projectSkill.getSkillId())
                .createdAt(projectSkill.getCreatedAt());

        if (projectSkill.getSkill() != null) {
            builder.skillName(projectSkill.getSkill().getName());
            if (projectSkill.getSkill().getCategory() != null) {
                builder.categoryName(projectSkill.getSkill().getCategory().getName());
            }
        }

        return builder.build();
    }
}
