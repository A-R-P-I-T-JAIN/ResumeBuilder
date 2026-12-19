package com.profileservice.profile.service;

import com.profileservice.profile.dto.request.AddExperienceSkillRequest;
import com.profileservice.profile.dto.response.ExperienceSkillResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for experience skill attachment operations.
 */
public interface ExperienceSkillService {

    /**
     * Returns all skills attached to an experience record.
     *
     * @param experienceId the experience ID
     * @return list of experience skill responses
     */
    List<ExperienceSkillResponse> getSkillsByExperienceId(UUID experienceId);

    /**
     * Attaches a master skill to an experience record.
     *
     * @param experienceId the experience ID
     * @param request      the add request
     * @return the experience skill mapping response
     */
    ExperienceSkillResponse addSkillToExperience(UUID experienceId, AddExperienceSkillRequest request);

    /**
     * Removes a skill attachment mapping from an experience record.
     * Does not delete the master skill.
     *
     * @param experienceId the experience ID
     * @param skillId      the master skill ID
     */
    void removeSkillFromExperience(UUID experienceId, UUID skillId);
}
