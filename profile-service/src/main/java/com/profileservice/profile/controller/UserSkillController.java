package com.profileservice.profile.controller;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.AddUserSkillRequest;
import com.profileservice.profile.dto.request.UpdateUserSkillRequest;
import com.profileservice.profile.dto.response.ApiResponse;
import com.profileservice.profile.dto.response.UserSkillGroupResponse;
import com.profileservice.profile.dto.response.UserSkillResponse;
import com.profileservice.profile.service.UserSkillService;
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
 * REST controller for user skill operations.
 * Manages the authenticated user's skill mappings.
 */
@RestController
@RequestMapping(AppConstants.PROFILE_BASE_PATH)
@Tag(name = "My Skills", description = "User skill management endpoints")
public class UserSkillController {

    private final UserSkillService userSkillService;

    public UserSkillController(UserSkillService userSkillService) {
        this.userSkillService = userSkillService;
    }

    /**
     * GET /api/profile/v1/my-skills
     * Returns the authenticated user's skills grouped by category.
     */
    @GetMapping(AppConstants.MY_SKILLS_PATH)
    @Operation(summary = "Get my skills",
            description = "Returns all skills attached to the authenticated user, grouped by category")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "User skills retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required")
    })
    public ResponseEntity<ApiResponse<List<UserSkillGroupResponse>>> getMySkills() {
        List<UserSkillGroupResponse> skills = userSkillService.getMySkills();
        return ResponseEntity.ok(
                ApiResponse.success(AppConstants.USER_SKILLS_RETRIEVED, skills));
    }

    /**
     * POST /api/profile/v1/my-skills
     * Attaches a master skill to the authenticated user's profile.
     */
    @PostMapping(AppConstants.MY_SKILLS_PATH)
    @Operation(summary = "Add skill to my profile",
            description = "Attaches a master skill to the authenticated user's profile")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
                    description = "Skill added to profile"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Skill not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409",
                    description = "Skill already added")
    })
    public ResponseEntity<ApiResponse<UserSkillResponse>> addSkill(
            @Valid @RequestBody AddUserSkillRequest request) {

        UserSkillResponse userSkill = userSkillService.addSkill(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(AppConstants.USER_SKILL_ADDED, userSkill));
    }

    /**
     * PATCH /api/profile/v1/my-skills/{id}
     * Updates the isPinned flag for a user skill.
     */
    @PatchMapping(AppConstants.MY_SKILLS_ID_PATH)
    @Operation(summary = "Update user skill",
            description = "Updates the isPinned flag for a user skill mapping")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "User skill updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "User skill not found")
    })
    public ResponseEntity<ApiResponse<UserSkillResponse>> updateSkill(
            @Parameter(description = "User skill mapping ID") @PathVariable UUID id,
            @Valid @RequestBody UpdateUserSkillRequest request) {

        UserSkillResponse userSkill = userSkillService.updateSkill(id, request);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.USER_SKILL_UPDATED, userSkill));
    }

    /**
     * DELETE /api/profile/v1/my-skills/{id}
     * Removes a skill mapping from the authenticated user's profile.
     */
    @DeleteMapping(AppConstants.MY_SKILLS_ID_PATH)
    @Operation(summary = "Remove skill from my profile",
            description = "Removes the skill mapping. Does not delete the master skill.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Skill removed from profile"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "User skill not found")
    })
    public ResponseEntity<ApiResponse<Void>> removeSkill(
            @Parameter(description = "User skill mapping ID") @PathVariable UUID id) {

        userSkillService.removeSkill(id);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.USER_SKILL_DELETED));
    }
}
