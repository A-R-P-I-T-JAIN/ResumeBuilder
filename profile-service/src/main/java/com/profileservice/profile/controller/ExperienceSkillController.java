package com.profileservice.profile.controller;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.AddExperienceSkillRequest;
import com.profileservice.profile.dto.response.ApiResponse;
import com.profileservice.profile.dto.response.ExperienceSkillResponse;
import com.profileservice.profile.service.ExperienceSkillService;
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
 * REST controller for experience skill attachment operations.
 */
@RestController
@RequestMapping(AppConstants.PROFILE_BASE_PATH)
@Tag(name = "Experience Skills", description = "Experience skill attachment endpoints")
public class ExperienceSkillController {

    private final ExperienceSkillService experienceSkillService;

    public ExperienceSkillController(ExperienceSkillService experienceSkillService) {
        this.experienceSkillService = experienceSkillService;
    }

    /**
     * GET /api/profile/v1/experience/{experienceId}/skills
     * Returns all skills attached to an experience record.
     */
    @GetMapping(AppConstants.EXPERIENCE_SKILLS_PATH)
    @Operation(summary = "Get experience skills",
            description = "Returns all master skills attached to an experience record")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Experience skills retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Experience record not found")
    })
    public ResponseEntity<ApiResponse<List<ExperienceSkillResponse>>> getExperienceSkills(
            @Parameter(description = "Experience ID") @PathVariable UUID experienceId) {

        List<ExperienceSkillResponse> skills = experienceSkillService.getSkillsByExperienceId(experienceId);
        return ResponseEntity.ok(
                ApiResponse.success(AppConstants.EXPERIENCE_SKILLS_RETRIEVED, skills));
    }

    /**
     * POST /api/profile/v1/experience/{experienceId}/skills
     * Attaches a master skill to an experience record.
     */
    @PostMapping(AppConstants.EXPERIENCE_SKILLS_PATH)
    @Operation(summary = "Attach skill to experience",
            description = "Attaches a master skill to an experience record. Does not create new skills.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
                    description = "Skill attached to experience"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Experience record or skill not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409",
                    description = "Skill already attached")
    })
    public ResponseEntity<ApiResponse<ExperienceSkillResponse>> addSkillToExperience(
            @Parameter(description = "Experience ID") @PathVariable UUID experienceId,
            @Valid @RequestBody AddExperienceSkillRequest request) {

        ExperienceSkillResponse skill = experienceSkillService
                .addSkillToExperience(experienceId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(AppConstants.EXPERIENCE_SKILL_ADDED, skill));
    }

    /**
     * DELETE /api/profile/v1/experience/{experienceId}/skills/{skillId}
     * Removes a skill mapping from an experience record. Never deletes the master skill.
     */
    @DeleteMapping(AppConstants.EXPERIENCE_SKILL_DELETE_PATH)
    @Operation(summary = "Remove skill from experience",
            description = "Removes the skill mapping. Does not delete the master skill.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Skill removed from experience"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Experience record or skill mapping not found")
    })
    public ResponseEntity<ApiResponse<Void>> removeSkillFromExperience(
            @Parameter(description = "Experience ID") @PathVariable UUID experienceId,
            @Parameter(description = "Master Skill ID") @PathVariable UUID skillId) {

        experienceSkillService.removeSkillFromExperience(experienceId, skillId);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.EXPERIENCE_SKILL_REMOVED));
    }
}
