package com.profileservice.profile.controller;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.response.ApiResponse;
import com.profileservice.profile.dto.response.SkillResponse;
import com.profileservice.profile.service.SkillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST controller for master skill operations.
 * Skills are system-managed and read-only for users.
 */
@RestController
@RequestMapping(AppConstants.PROFILE_BASE_PATH)
@Tag(name = "Skills", description = "Master skills endpoints (read-only)")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    /**
     * GET /api/profile/v1/skills
     * Searches and paginates master skills with optional filters.
     */
    @GetMapping(AppConstants.SKILLS_PATH)
    @Operation(summary = "Search skills",
            description = "Paginated skill search with optional name, category, and active filters. " +
                    "Search supports partial matching (e.g. 'Spr' matches 'Spring Boot').")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Skills retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required")
    })
    public ResponseEntity<ApiResponse<Page<SkillResponse>>> searchSkills(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Partial name search") @RequestParam(required = false) String search,
            @Parameter(description = "Filter by category ID") @RequestParam(required = false) UUID categoryId,
            @Parameter(description = "Filter by active status") @RequestParam(required = false) Boolean active) {

        Page<SkillResponse> skills = skillService.searchSkills(page, size, search, categoryId, active);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.SKILLS_RETRIEVED, skills));
    }

    /**
     * GET /api/profile/v1/skills/{id}
     * Returns complete skill details by ID.
     */
    @GetMapping(AppConstants.SKILLS_ID_PATH)
    @Operation(summary = "Get skill by ID",
            description = "Returns complete details for a specific skill")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Skill retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Skill not found")
    })
    public ResponseEntity<ApiResponse<SkillResponse>> getSkillById(
            @Parameter(description = "Skill ID") @PathVariable UUID id) {

        SkillResponse skill = skillService.getSkillById(id);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.SKILL_RETRIEVED, skill));
    }
}
