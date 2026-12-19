package com.profileservice.profile.controller;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.CreateHighlightRequest;
import com.profileservice.profile.dto.request.UpdateHighlightRequest;
import com.profileservice.profile.dto.response.ApiResponse;
import com.profileservice.profile.dto.response.ProjectHighlightResponse;
import com.profileservice.profile.service.ProjectHighlightService;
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
 * REST controller for project highlight operations.
 */
@RestController
@RequestMapping(AppConstants.PROFILE_BASE_PATH)
@Tag(name = "Project Highlights", description = "Project highlight / bullet point endpoints")
public class ProjectHighlightController {

    private final ProjectHighlightService highlightService;

    public ProjectHighlightController(ProjectHighlightService highlightService) {
        this.highlightService = highlightService;
    }

    /**
     * GET /api/profile/v1/projects/{projectId}/highlights
     * Returns all highlights for a project ordered by displayOrder.
     */
    @GetMapping(AppConstants.PROJECT_HIGHLIGHTS_PATH)
    @Operation(summary = "Get project highlights",
            description = "Returns all highlights for a project ordered by display order")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Highlights retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Project not found")
    })
    public ResponseEntity<ApiResponse<List<ProjectHighlightResponse>>> getHighlights(
            @Parameter(description = "Project ID") @PathVariable UUID projectId) {

        List<ProjectHighlightResponse> highlights = highlightService
                .getHighlightsByProjectId(projectId);
        return ResponseEntity.ok(
                ApiResponse.success(AppConstants.HIGHLIGHTS_RETRIEVED, highlights));
    }

    /**
     * POST /api/profile/v1/projects/{projectId}/highlights
     * Creates a new highlight for a project.
     */
    @PostMapping(AppConstants.PROJECT_HIGHLIGHTS_PATH)
    @Operation(summary = "Add project highlight",
            description = "Adds a new highlight / bullet point to a project")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
                    description = "Highlight created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Project not found")
    })
    public ResponseEntity<ApiResponse<ProjectHighlightResponse>> createHighlight(
            @Parameter(description = "Project ID") @PathVariable UUID projectId,
            @Valid @RequestBody CreateHighlightRequest request) {

        ProjectHighlightResponse highlight = highlightService
                .createHighlight(projectId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(AppConstants.HIGHLIGHT_CREATED, highlight));
    }

    /**
     * PATCH /api/profile/v1/projects/highlights/{highlightId}
     * Partially updates a highlight.
     */
    @PatchMapping(AppConstants.PROJECT_HIGHLIGHT_ID_PATH)
    @Operation(summary = "Update project highlight",
            description = "Partially updates a highlight. Only provided fields are updated.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Highlight updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Highlight not found")
    })
    public ResponseEntity<ApiResponse<ProjectHighlightResponse>> updateHighlight(
            @Parameter(description = "Highlight ID") @PathVariable UUID highlightId,
            @Valid @RequestBody UpdateHighlightRequest request) {

        ProjectHighlightResponse highlight = highlightService
                .updateHighlight(highlightId, request);
        return ResponseEntity.ok(
                ApiResponse.success(AppConstants.HIGHLIGHT_UPDATED, highlight));
    }

    /**
     * DELETE /api/profile/v1/projects/highlights/{highlightId}
     * Deletes a highlight.
     */
    @DeleteMapping(AppConstants.PROJECT_HIGHLIGHT_ID_PATH)
    @Operation(summary = "Delete project highlight",
            description = "Deletes a highlight from a project")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Highlight deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Highlight not found")
    })
    public ResponseEntity<ApiResponse<Void>> deleteHighlight(
            @Parameter(description = "Highlight ID") @PathVariable UUID highlightId) {

        highlightService.deleteHighlight(highlightId);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.HIGHLIGHT_DELETED));
    }
}
