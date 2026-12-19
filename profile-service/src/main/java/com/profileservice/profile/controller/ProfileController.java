package com.profileservice.profile.controller;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.UpdateProfileRequest;
import com.profileservice.profile.dto.response.ApiResponse;
import com.profileservice.profile.dto.response.UserProfileResponse;
import com.profileservice.profile.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for user profile operations.
 */
@RestController
@RequestMapping(AppConstants.PROFILE_BASE_PATH)
@Tag(name = "Profile", description = "User profile management endpoints")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    /**
     * GET /api/profile/v1/export
     * Exports the aggregated career profile for the authenticated user.
     */
    @GetMapping("/export")
    @Operation(summary = "Export aggregated profile",
            description = "Retrieves all career profile items in a single response")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Aggregated profile exported successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Profile not found")
    })
    public ResponseEntity<ApiResponse<com.profileservice.profile.dto.response.MasterProfileResponse>> exportProfile() {
        com.profileservice.profile.dto.response.MasterProfileResponse aggregated = profileService.exportMasterProfile();
        return ResponseEntity.ok(ApiResponse.success("Aggregated profile exported successfully", aggregated));
    }

    /**
     * GET /api/profile/v1/me
     * Returns the current user's complete profile.
     */
    @GetMapping(AppConstants.ME_PATH)
    @Operation(summary = "Get current user profile",
            description = "Retrieves the complete profile of the authenticated user")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Profile retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Profile not found")
    })
    public ResponseEntity<ApiResponse<UserProfileResponse>> getMyProfile() {
        UserProfileResponse profile = profileService.getMyProfile();
        return ResponseEntity.ok(ApiResponse.success(AppConstants.PROFILE_RETRIEVED, profile));
    }

    /**
     * PATCH /api/profile/v1/me
     * Partially updates the current user's profile.
     */
    @PatchMapping(AppConstants.ME_PATH)
    @Operation(summary = "Update current user profile",
            description = "Partially updates the profile. Only provided fields are updated.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Profile updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Profile not found")
    })
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateMyProfile(
            @Valid @RequestBody UpdateProfileRequest request) {

        UserProfileResponse profile = profileService.updateMyProfile(request);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.PROFILE_UPDATED, profile));
     }

    /**
     * POST /api/profile/v1/me
     * Creates a new profile for the authenticated user.
     */
    @PostMapping(AppConstants.ME_PATH)
    @Operation(summary = "Create current user profile",
            description = "Initializes a career profile record for the authenticated user. The request body is optional.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Profile created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Profile already exists")
    })
    public ResponseEntity<ApiResponse<UserProfileResponse>> createMyProfile(
            @Valid @RequestBody(required = false) UpdateProfileRequest request) {

        UserProfileResponse profile = profileService.createMyProfile(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(AppConstants.PROFILE_CREATED, profile));
    }
}
