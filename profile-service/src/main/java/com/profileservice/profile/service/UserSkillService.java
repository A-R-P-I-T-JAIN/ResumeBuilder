package com.profileservice.profile.service;

import com.profileservice.profile.dto.request.AddUserSkillRequest;
import com.profileservice.profile.dto.request.UpdateUserSkillRequest;
import com.profileservice.profile.dto.response.UserSkillGroupResponse;
import com.profileservice.profile.dto.response.UserSkillResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for user skill operations.
 */
public interface UserSkillService {

    /**
     * Returns the authenticated user's skills grouped by category.
     *
     * @return list of skills grouped by category
     */
    List<UserSkillGroupResponse> getMySkills();

    /**
     * Attaches a master skill to the authenticated user's profile.
     *
     * @param request the add user skill request
     * @return the created user skill response
     */
    UserSkillResponse addSkill(AddUserSkillRequest request);

    /**
     * Updates the isPinned flag for a user skill.
     *
     * @param id      the user skill mapping ID
     * @param request the update request
     * @return the updated user skill response
     */
    UserSkillResponse updateSkill(UUID id, UpdateUserSkillRequest request);

    /**
     * Removes a skill mapping from the authenticated user's profile.
     * Does not delete the master skill.
     *
     * @param id the user skill mapping ID
     */
    void removeSkill(UUID id);
}
