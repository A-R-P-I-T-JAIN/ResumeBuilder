package com.profileservice.profile.controller;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.CreateEducationRequest;
import com.profileservice.profile.dto.request.UpdateEducationRequest;
import com.profileservice.profile.dto.response.ApiResponse;
import com.profileservice.profile.dto.response.EducationResponse;
import com.profileservice.profile.service.EducationService;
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
 * REST controller for education record operations.
 */
@RestController
@RequestMapping(AppConstants.PROFILE_BASE_PATH)
@Tag(name = "Education", description = "Education record management endpoints")
public class EducationController {

    private final EducationService educationService;

    public EducationController(EducationService educationService) {
        this.educationService = educationService;
    }

    /**
     * GET /api/profile/v1/education
     * Returns all education records for the current user, ordered by end date descending.
     */
    @GetMapping(AppConstants.EDUCATION_PATH)
    @Operation(summary = "Get all education records",
            description = "Retrieves all education records for the authenticated user, ordered by end date descending")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Education records retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<ApiResponse<List<EducationResponse>>> getAllEducation() {
        List<EducationResponse> educations = educationService.getAllEducation();
        return ResponseEntity.ok(
                ApiResponse.success(AppConstants.EDUCATION_LIST_RETRIEVED, educations));
    }

    /**
     * POST /api/profile/v1/education
     * Creates a new education record.
     */
    @PostMapping(AppConstants.EDUCATION_PATH)
    @Operation(summary = "Create education record",
            description = "Creates a new education record for the authenticated user")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Education record created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<ApiResponse<EducationResponse>> createEducation(
            @Valid @RequestBody CreateEducationRequest request) {

        EducationResponse education = educationService.createEducation(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(AppConstants.EDUCATION_CREATED, education));
    }

    /**
     * PATCH /api/profile/v1/education/{id}
     * Partially updates an education record.
     */
    @PatchMapping(AppConstants.EDUCATION_ID_PATH)
    @Operation(summary = "Update education record",
            description = "Partially updates an education record. Only provided fields are updated.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Education record updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Education record not found")
    })
    public ResponseEntity<ApiResponse<EducationResponse>> updateEducation(
            @Parameter(description = "Education record ID") @PathVariable UUID id,
            @Valid @RequestBody UpdateEducationRequest request) {

        EducationResponse education = educationService.updateEducation(id, request);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.EDUCATION_UPDATED, education));
    }

    /**
     * DELETE /api/profile/v1/education/{id}
     * Deletes an education record.
     */
    @DeleteMapping(AppConstants.EDUCATION_ID_PATH)
    @Operation(summary = "Delete education record",
            description = "Deletes an education record owned by the authenticated user")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Education record deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Education record not found")
    })
    public ResponseEntity<ApiResponse<Void>> deleteEducation(
            @Parameter(description = "Education record ID") @PathVariable UUID id) {

        educationService.deleteEducation(id);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.EDUCATION_DELETED));
    }
}
