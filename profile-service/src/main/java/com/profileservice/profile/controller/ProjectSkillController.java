package com.profileservice.profile.controller;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.AddProjectSkillRequest;
import com.profileservice.profile.dto.response.ApiResponse;
import com.profileservice.profile.dto.response.ProjectSkillResponse;
import com.profileservice.profile.service.ProjectSkillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for project skill operations.
 */
@RestController
@RequestMapping(AppConstants.PROFILE_BASE_PATH)
@Tag(name = "Project Skills", description = "Project skill attachment endpoints")
public class ProjectSkillController {

    private final ProjectSkillService projectSkillService;

    public ProjectSkillController(ProjectSkillService projectSkillService) {
        this.projectSkillService = projectSkillService;
    }

    /**
     * GET /api/profile/v1/projects/{projectId}/skills
     * Returns all skills attached to a project.
     */
    @GetMapping(AppConstants.PROJECT_SKILLS_PATH)
    @Operation(summary = "Get project skills",
            description = "Returns all master skills attached to a project")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Project skills retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Project not found")
    })
    public ResponseEntity<ApiResponse<List<ProjectSkillResponse>>> getProjectSkills(
            @Parameter(description = "Project ID") @PathVariable UUID projectId) {

        List<ProjectSkillResponse> skills = projectSkillService.getSkillsByProjectId(projectId);
        return ResponseEntity.ok(
                ApiResponse.success(AppConstants.PROJECT_SKILLS_RETRIEVED, skills));
    }

    /**
     * POST /api/profile/v1/projects/{projectId}/skills
     * Attaches a master skill to a project.
     */
    @PostMapping(AppConstants.PROJECT_SKILLS_PATH)
    @Operation(summary = "Attach skill to project",
            description = "Attaches a master skill to a project. Does not create new skills.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
                    description = "Skill attached to project"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Project or skill not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409",
                    description = "Skill already attached")
    })
    public ResponseEntity<ApiResponse<ProjectSkillResponse>> addSkillToProject(
            @Parameter(description = "Project ID") @PathVariable UUID projectId,
            @Valid @RequestBody AddProjectSkillRequest request) {

        ProjectSkillResponse skill = projectSkillService
                .addSkillToProject(projectId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(AppConstants.PROJECT_SKILL_ADDED, skill));
    }

    /**
     * DELETE /api/profile/v1/projects/{projectId}/skills/{skillId}
     * Removes a skill mapping from a project. Never deletes the master skill.
     */
    @DeleteMapping(AppConstants.PROJECT_SKILL_DELETE_PATH)
    @Operation(summary = "Remove skill from project",
            description = "Removes the skill mapping. Does not delete the master skill.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Skill removed from project"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Project or skill mapping not found")
    })
    public ResponseEntity<ApiResponse<Void>> removeSkillFromProject(
            @Parameter(description = "Project ID") @PathVariable UUID projectId,
            @Parameter(description = "Master Skill ID") @PathVariable UUID skillId) {

        projectSkillService.removeSkillFromProject(projectId, skillId);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.PROJECT_SKILL_REMOVED));
    }
}
