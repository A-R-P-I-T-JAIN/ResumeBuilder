package com.profileservice.profile.service;

import com.profileservice.profile.dto.request.CreateAchievementRequest;
import com.profileservice.profile.dto.request.UpdateAchievementRequest;
import com.profileservice.profile.dto.response.AchievementResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for achievement operations.
 */
public interface AchievementService {

    /**
     * Returns all achievements of the authenticated user.
     * Ordered by pinned first, then achievementDate descending.
     *
     * @return list of achievement responses
     */
    List<AchievementResponse> getAllAchievements();

    /**
     * Returns achievement details by ID.
     *
     * @param id the achievement ID
     * @return the achievement response
     */
    AchievementResponse getAchievementById(UUID id);

    /**
     * Creates a new achievement.
     *
     * @param request the create request
     * @return the created achievement response
     */
    AchievementResponse createAchievement(CreateAchievementRequest request);

    /**
     * Partially updates an achievement.
     *
     * @param id      the achievement ID
     * @param request the partial update request
     * @return the updated achievement response
     */
    AchievementResponse updateAchievement(UUID id, UpdateAchievementRequest request);

    /**
     * Deletes an achievement.
     *
     * @param id the achievement ID
     */
    void deleteAchievement(UUID id);
}
