package com.profileservice.profile.controller;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.response.ApiResponse;
import com.profileservice.profile.dto.response.SkillCategoryResponse;
import com.profileservice.profile.service.SkillCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for skill category operations.
 * Categories are system-managed and read-only for users.
 */
@RestController
@RequestMapping(AppConstants.PROFILE_BASE_PATH)
@Tag(name = "Skill Categories", description = "Master skill category endpoints (read-only)")
public class SkillCategoryController {

    private final SkillCategoryService skillCategoryService;

    public SkillCategoryController(SkillCategoryService skillCategoryService) {
        this.skillCategoryService = skillCategoryService;
    }

    /**
     * GET /api/profile/v1/skill-categories
     * Returns all active skill categories ordered by display order.
     */
    @GetMapping(AppConstants.SKILL_CATEGORIES_PATH)
    @Operation(summary = "Get all skill categories",
            description = "Returns all active skill categories ordered by display order")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Categories retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
                    description = "Authentication required")
    })
    public ResponseEntity<ApiResponse<List<SkillCategoryResponse>>> getAllCategories() {
        List<SkillCategoryResponse> categories = skillCategoryService.getAllActiveCategories();
        return ResponseEntity.ok(
                ApiResponse.success(AppConstants.SKILL_CATEGORIES_RETRIEVED, categories));
    }
}
