package com.profileservice.profile.service;

import com.profileservice.profile.dto.response.SkillCategoryResponse;

import java.util.List;

/**
 * Service interface for skill category operations.
 */
public interface SkillCategoryService {

    /**
     * Returns all active skill categories ordered by display order.
     *
     * @return list of active skill category responses
     */
    List<SkillCategoryResponse> getAllActiveCategories();
}
