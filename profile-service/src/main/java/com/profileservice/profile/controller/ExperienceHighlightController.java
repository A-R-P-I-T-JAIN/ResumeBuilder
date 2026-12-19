package com.profileservice.profile.controller;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.CreateExperienceHighlightRequest;
import com.profileservice.profile.dto.request.UpdateExperienceHighlightRequest;
import com.profileservice.profile.dto.response.ApiResponse;
import com.profileservice.profile.dto.response.ExperienceHighlightResponse;
import com.profileservice.profile.service.ExperienceHighlightService;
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
 * REST controller for work experience highlight operations.
 */
@RestController
@RequestMapping(AppConstants.PROFILE_BASE_PATH)
@Tag(name = "Experience Highlights", description = "Work experience highlight / bullet point endpoints")
public class ExperienceHighlightController {

    private final ExperienceHighlightService highlightService;

    public ExperienceHighlightController(ExperienceHighlightService highlightService) {
        this.highlightService = highlightService;
    }

    /**
     * GET /api/profile/v1/experience/{experienceId}/highlights
     * Returns all highlights for an experience ordered by displayOrder.
     */
    @GetMapping(AppConstants.EXPERIENCE_HIGHLIGHTS_PATH)
    @Operation(summary = "Get experience highlights",
            description = "Returns all highlights for an experience ordered by display order")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Highlights retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Experience record not found")
    })
    public ResponseEntity<ApiResponse<List<ExperienceHighlightResponse>>> getHighlights(
            @Parameter(description = "Experience ID") @PathVariable UUID experienceId) {

        List<ExperienceHighlightResponse> highlights = highlightService
                .getHighlightsByExperienceId(experienceId);
        return ResponseEntity.ok(
                ApiResponse.success(AppConstants.EXPERIENCE_HIGHLIGHTS_RETRIEVED, highlights));
    }

    /**
     * POST /api/profile/v1/experience/{experienceId}/highlights
     * Adds a highlight to an experience record.
     */
    @PostMapping(AppConstants.EXPERIENCE_HIGHLIGHTS_PATH)
    @Operation(summary = "Add experience highlight",
            description = "Adds a new highlight / bullet point to a work experience record")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
                    description = "Highlight created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Experience record not found")
    })
    public ResponseEntity<ApiResponse<ExperienceHighlightResponse>> createHighlight(
            @Parameter(description = "Experience ID") @PathVariable UUID experienceId,
            @Valid @RequestBody CreateExperienceHighlightRequest request) {

        ExperienceHighlightResponse highlight = highlightService
                .createHighlight(experienceId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(AppConstants.EXPERIENCE_HIGHLIGHT_CREATED, highlight));
    }

    /**
     * PATCH /api/profile/v1/experience/highlights/{highlightId}
     * Partially updates a highlight.
     */
    @PatchMapping(AppConstants.EXPERIENCE_HIGHLIGHT_ID_PATH)
    @Operation(summary = "Update experience highlight",
            description = "Partially updates an experience highlight. Only provided fields are updated.")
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
    public ResponseEntity<ApiResponse<ExperienceHighlightResponse>> updateHighlight(
            @Parameter(description = "Highlight ID") @PathVariable UUID highlightId,
            @Valid @RequestBody UpdateExperienceHighlightRequest request) {

        ExperienceHighlightResponse highlight = highlightService
                .updateHighlight(highlightId, request);
        return ResponseEntity.ok(
                ApiResponse.success(AppConstants.EXPERIENCE_HIGHLIGHT_UPDATED, highlight));
    }

    /**
     * DELETE /api/profile/v1/experience/highlights/{highlightId}
     * Deletes a highlight.
     */
    @DeleteMapping(AppConstants.EXPERIENCE_HIGHLIGHT_ID_PATH)
    @Operation(summary = "Delete experience highlight",
            description = "Deletes a highlight from an experience record")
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
        return ResponseEntity.ok(ApiResponse.success(AppConstants.EXPERIENCE_HIGHLIGHT_DELETED));
    }
}
