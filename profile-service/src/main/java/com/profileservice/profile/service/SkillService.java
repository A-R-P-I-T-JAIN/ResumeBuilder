package com.profileservice.profile.service;

import com.profileservice.profile.dto.response.SkillResponse;
import org.springframework.data.domain.Page;

import java.util.UUID;

/**
 * Service interface for master skill operations.
 */
public interface SkillService {

    /**
     * Searches and paginates master skills with optional filters.
     *
     * @param page       page number (0-based)
     * @param size       page size
     * @param search     partial name match (nullable)
     * @param categoryId filter by category (nullable)
     * @param active     filter by active status (nullable)
     * @return paginated skill results
     */
    Page<SkillResponse> searchSkills(int page, int size, String search,
                                     UUID categoryId, Boolean active);

    /**
     * Returns a skill by its ID.
     *
     * @param id the skill ID
     * @return the skill response
     */
    SkillResponse getSkillById(UUID id);
}
