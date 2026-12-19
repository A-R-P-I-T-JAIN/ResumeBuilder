package com.profileservice.profile.controller;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.CreateExperienceRequest;
import com.profileservice.profile.dto.request.UpdateExperienceRequest;
import com.profileservice.profile.dto.response.ApiResponse;
import com.profileservice.profile.dto.response.ExperienceResponse;
import com.profileservice.profile.service.ExperienceService;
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
 * REST controller for work experience operations.
 */
@RestController
@RequestMapping(AppConstants.PROFILE_BASE_PATH)
@Tag(name = "Experience", description = "Work experience management endpoints")
public class ExperienceController {

    private final ExperienceService experienceService;

    public ExperienceController(ExperienceService experienceService) {
        this.experienceService = experienceService;
    }

    /**
     * GET /api/profile/v1/experience
     * Returns all experience records for the authenticated user.
     */
    @GetMapping(AppConstants.EXPERIENCE_PATH)
    @Operation(summary = "Get all experience records",
            description = "Returns all work experience records of the authenticated user, pinned first, then by currently working, then by end date descending")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Experience records retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required")
    })
    public ResponseEntity<ApiResponse<List<ExperienceResponse>>> getAllExperiences() {
        List<ExperienceResponse> experiences = experienceService.getAllExperiences();
        return ResponseEntity.ok(ApiResponse.success(AppConstants.EXPERIENCE_LIST_RETRIEVED, experiences));
    }

    /**
     * GET /api/profile/v1/experience/{id}
     * Returns complete experience details with highlights and skills.
     */
    @GetMapping(AppConstants.EXPERIENCE_ID_PATH)
    @Operation(summary = "Get experience record by ID",
            description = "Returns complete work experience details including highlights and skills")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Experience record retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Experience record not found")
    })
    public ResponseEntity<ApiResponse<ExperienceResponse>> getExperienceById(
            @Parameter(description = "Experience ID") @PathVariable UUID id) {

        ExperienceResponse experience = experienceService.getExperienceById(id);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.EXPERIENCE_RETRIEVED, experience));
    }

    /**
     * POST /api/profile/v1/experience
     * Creates a new experience record.
     */
    @PostMapping(AppConstants.EXPERIENCE_PATH)
    @Operation(summary = "Create experience record",
            description = "Creates a new experience record. Highlights and skills are managed separately.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
                    description = "Experience record created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required")
    })
    public ResponseEntity<ApiResponse<ExperienceResponse>> createExperience(
            @Valid @RequestBody CreateExperienceRequest request) {

        ExperienceResponse experience = experienceService.createExperience(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(AppConstants.EXPERIENCE_CREATED, experience));
    }

    /**
     * PATCH /api/profile/v1/experience/{id}
     * Partially updates an experience record.
     */
    @PatchMapping(AppConstants.EXPERIENCE_ID_PATH)
    @Operation(summary = "Update experience record",
            description = "Partially updates an experience record. Only provided fields are updated.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Experience record updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Experience record not found")
    })
    public ResponseEntity<ApiResponse<ExperienceResponse>> updateExperience(
            @Parameter(description = "Experience ID") @PathVariable UUID id,
            @Valid @RequestBody UpdateExperienceRequest request) {

        ExperienceResponse experience = experienceService.updateExperience(id, request);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.EXPERIENCE_UPDATED, experience));
    }

    /**
     * DELETE /api/profile/v1/experience/{id}
     * Deletes an experience record and cascades to highlights and experience skills.
     */
    @DeleteMapping(AppConstants.EXPERIENCE_ID_PATH)
    @Operation(summary = "Delete experience record",
            description = "Deletes an experience record and cascades to highlights and experience skills")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Experience record deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Experience record not found")
    })
    public ResponseEntity<ApiResponse<Void>> deleteExperience(
            @Parameter(description = "Experience ID") @PathVariable UUID id) {

        experienceService.deleteExperience(id);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.EXPERIENCE_DELETED));
    }
}
