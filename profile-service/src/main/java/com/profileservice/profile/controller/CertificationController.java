package com.profileservice.profile.controller;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.CreateCertificationRequest;
import com.profileservice.profile.dto.request.UpdateCertificationRequest;
import com.profileservice.profile.dto.response.ApiResponse;
import com.profileservice.profile.dto.response.CertificationResponse;
import com.profileservice.profile.service.CertificationService;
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
 * REST controller for professional certification operations.
 */
@RestController
@RequestMapping(AppConstants.PROFILE_BASE_PATH)
@Tag(name = "Certifications", description = "Professional certifications management endpoints")
public class CertificationController {

    private final CertificationService certificationService;

    public CertificationController(CertificationService certificationService) {
        this.certificationService = certificationService;
    }

    /**
     * GET /api/profile/v1/certifications
     * Returns all certifications for the authenticated user.
     */
    @GetMapping(AppConstants.CERTIFICATIONS_PATH)
    @Operation(summary = "Get all certifications",
            description = "Returns all certifications of the authenticated user, pinned first, then by issue date descending")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Certifications retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required")
    })
    public ResponseEntity<ApiResponse<List<CertificationResponse>>> getAllCertifications() {
        List<CertificationResponse> certifications = certificationService.getAllCertifications();
        return ResponseEntity.ok(ApiResponse.success(AppConstants.CERTIFICATIONS_RETRIEVED, certifications));
    }

    /**
     * GET /api/profile/v1/certifications/{id}
     * Returns details of a certification by ID.
     */
    @GetMapping(AppConstants.CERTIFICATIONS_ID_PATH)
    @Operation(summary = "Get certification by ID",
            description = "Returns complete details for a specific certification record")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Certification retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Certification not found")
    })
    public ResponseEntity<ApiResponse<CertificationResponse>> getCertificationById(
            @Parameter(description = "Certification ID") @PathVariable UUID id) {

        CertificationResponse certification = certificationService.getCertificationById(id);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.CERTIFICATION_RETRIEVED, certification));
    }

    /**
     * POST /api/profile/v1/certifications
     * Creates a new certification.
     */
    @PostMapping(AppConstants.CERTIFICATIONS_PATH)
    @Operation(summary = "Create certification",
            description = "Creates a new professional certification record for the authenticated user")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
                    description = "Certification created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required")
    })
    public ResponseEntity<ApiResponse<CertificationResponse>> createCertification(
            @Valid @RequestBody CreateCertificationRequest request) {

        CertificationResponse certification = certificationService.createCertification(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(AppConstants.CERTIFICATION_CREATED, certification));
    }

    /**
     * PATCH /api/profile/v1/certifications/{id}
     * Partially updates a certification.
     */
    @PatchMapping(AppConstants.CERTIFICATIONS_ID_PATH)
    @Operation(summary = "Update certification",
            description = "Partially updates a certification record. Only provided fields are updated.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Certification updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Certification not found")
    })
    public ResponseEntity<ApiResponse<CertificationResponse>> updateCertification(
            @Parameter(description = "Certification ID") @PathVariable UUID id,
            @Valid @RequestBody UpdateCertificationRequest request) {

        CertificationResponse certification = certificationService.updateCertification(id, request);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.CERTIFICATION_UPDATED, certification));
    }

    /**
     * DELETE /api/profile/v1/certifications/{id}
     * Deletes a certification.
     */
    @DeleteMapping(AppConstants.CERTIFICATIONS_ID_PATH)
    @Operation(summary = "Delete certification",
            description = "Deletes a professional certification record from the database")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Certification deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Certification not found")
    })
    public ResponseEntity<ApiResponse<Void>> deleteCertification(
            @Parameter(description = "Certification ID") @PathVariable UUID id) {

        certificationService.deleteCertification(id);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.CERTIFICATION_DELETED));
    }
}
