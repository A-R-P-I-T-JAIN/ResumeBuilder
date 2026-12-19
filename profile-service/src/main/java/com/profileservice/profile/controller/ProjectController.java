package com.profileservice.profile.controller;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.CreateProjectRequest;
import com.profileservice.profile.dto.request.UpdateProjectRequest;
import com.profileservice.profile.dto.response.ApiResponse;
import com.profileservice.profile.dto.response.ProjectResponse;
import com.profileservice.profile.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for project operations.
 */
@RestController
@RequestMapping(AppConstants.PROFILE_BASE_PATH)
@Tag(name = "Projects", description = "Project management endpoints")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /**
     * GET /api/profile/v1/projects
     * Returns all projects for the authenticated user.
     */
    @GetMapping(AppConstants.PROJECTS_PATH)
    @Operation(summary = "Get all projects",
            description = "Returns all projects for the authenticated user, pinned first, then by updatedAt descending")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Projects retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required")
    })
    public ResponseEntity<ApiResponse<List<ProjectResponse>>> getAllProjects() {
        List<ProjectResponse> projects = projectService.getAllProjects();
        return ResponseEntity.ok(ApiResponse.success(AppConstants.PROJECTS_RETRIEVED, projects));
    }

    /**
     * GET /api/profile/v1/projects/{id}
     * Returns complete project details with highlights and skills.
     */
    @GetMapping(AppConstants.PROJECTS_ID_PATH)
    @Operation(summary = "Get project by ID",
            description = "Returns complete project details including highlights and skills")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Project retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Project not found")
    })
    public ResponseEntity<ApiResponse<ProjectResponse>> getProjectById(
            @Parameter(description = "Project ID") @PathVariable UUID id) {

        ProjectResponse project = projectService.getProjectById(id);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.PROJECT_RETRIEVED, project));
    }

    /**
     * POST /api/profile/v1/projects
     * Creates a new project.
     */
    @PostMapping(AppConstants.PROJECTS_PATH)
    @Operation(summary = "Create project",
            description = "Creates a new project. Highlights and skills are managed separately.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
                    description = "Project created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required")
    })
    public ResponseEntity<ApiResponse<ProjectResponse>> createProject(
            @Valid @RequestBody CreateProjectRequest request) {

        ProjectResponse project = projectService.createProject(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(AppConstants.PROJECT_CREATED, project));
    }

    /**
     * PATCH /api/profile/v1/projects/{id}
     * Partially updates a project.
     */
    @PatchMapping(AppConstants.PROJECTS_ID_PATH)
    @Operation(summary = "Update project",
            description = "Partially updates a project. Only provided fields are updated.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Project updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Project not found")
    })
    public ResponseEntity<ApiResponse<ProjectResponse>> updateProject(
            @Parameter(description = "Project ID") @PathVariable UUID id,
            @Valid @RequestBody UpdateProjectRequest request) {

        ProjectResponse project = projectService.updateProject(id, request);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.PROJECT_UPDATED, project));
    }

    /**
     * DELETE /api/profile/v1/projects/{id}
     * Deletes a project and all associated highlights and skills.
     */
    @DeleteMapping(AppConstants.PROJECTS_ID_PATH)
    @Operation(summary = "Delete project",
            description = "Deletes a project and cascades to highlights and project skills")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Project deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Project not found")
    })
    public ResponseEntity<ApiResponse<Void>> deleteProject(
            @Parameter(description = "Project ID") @PathVariable UUID id) {

        projectService.deleteProject(id);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.PROJECT_DELETED));
    }
}
