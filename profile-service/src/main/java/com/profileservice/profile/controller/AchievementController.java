package com.profileservice.profile.controller;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.CreateAchievementRequest;
import com.profileservice.profile.dto.request.UpdateAchievementRequest;
import com.profileservice.profile.dto.response.AchievementResponse;
import com.profileservice.profile.dto.response.ApiResponse;
import com.profileservice.profile.service.AchievementService;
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
 * REST controller for career achievement operations.
 */
@RestController
@RequestMapping(AppConstants.PROFILE_BASE_PATH)
@Tag(name = "Achievements", description = "Career achievements management endpoints")
public class AchievementController {

    private final AchievementService achievementService;

    public AchievementController(AchievementService achievementService) {
        this.achievementService = achievementService;
    }

    /**
     * GET /api/profile/v1/achievements
     * Returns all achievements for the authenticated user.
     */
    @GetMapping(AppConstants.ACHIEVEMENTS_PATH)
    @Operation(summary = "Get all achievements",
            description = "Returns all achievements of the authenticated user, pinned first, then by achievement date descending")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Achievements retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required")
    })
    public ResponseEntity<ApiResponse<List<AchievementResponse>>> getAllAchievements() {
        List<AchievementResponse> achievements = achievementService.getAllAchievements();
        return ResponseEntity.ok(ApiResponse.success(AppConstants.ACHIEVEMENTS_RETRIEVED, achievements));
    }

    /**
     * GET /api/profile/v1/achievements/{id}
     * Returns details of an achievement by ID.
     */
    @GetMapping(AppConstants.ACHIEVEMENTS_ID_PATH)
    @Operation(summary = "Get achievement by ID",
            description = "Returns complete details for a specific achievement record")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Achievement retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Achievement not found")
    })
    public ResponseEntity<ApiResponse<AchievementResponse>> getAchievementById(
            @Parameter(description = "Achievement ID") @PathVariable UUID id) {

        AchievementResponse achievement = achievementService.getAchievementById(id);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.ACHIEVEMENT_RETRIEVED, achievement));
    }

    /**
     * POST /api/profile/v1/achievements
     * Creates a new achievement.
     */
    @PostMapping(AppConstants.ACHIEVEMENTS_PATH)
    @Operation(summary = "Create achievement",
            description = "Creates a new career achievement record for the authenticated user")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
                    description = "Achievement created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required")
    })
    public ResponseEntity<ApiResponse<AchievementResponse>> createAchievement(
            @Valid @RequestBody CreateAchievementRequest request) {

        AchievementResponse achievement = achievementService.createAchievement(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(AppConstants.ACHIEVEMENT_CREATED, achievement));
    }

    /**
     * PATCH /api/profile/v1/achievements/{id}
     * Partially updates an achievement.
     */
    @PatchMapping(AppConstants.ACHIEVEMENTS_ID_PATH)
    @Operation(summary = "Update achievement",
            description = "Partially updates an achievement record. Only provided fields are updated.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Achievement updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Achievement not found")
    })
    public ResponseEntity<ApiResponse<AchievementResponse>> updateAchievement(
            @Parameter(description = "Achievement ID") @PathVariable UUID id,
            @Valid @RequestBody UpdateAchievementRequest request) {

        AchievementResponse achievement = achievementService.updateAchievement(id, request);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.ACHIEVEMENT_UPDATED, achievement));
    }

    /**
     * DELETE /api/profile/v1/achievements/{id}
     * Deletes an achievement.
     */
    @DeleteMapping(AppConstants.ACHIEVEMENTS_ID_PATH)
    @Operation(summary = "Delete achievement",
            description = "Deletes a career achievement record from the database")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Achievement deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Achievement not found")
    })
    public ResponseEntity<ApiResponse<Void>> deleteAchievement(
            @Parameter(description = "Achievement ID") @PathVariable UUID id) {

        achievementService.deleteAchievement(id);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.ACHIEVEMENT_DELETED));
    }
}
