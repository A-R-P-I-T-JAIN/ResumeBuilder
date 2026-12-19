package com.profileservice.profile.service;

import com.profileservice.profile.dto.request.CreateExperienceRequest;
import com.profileservice.profile.dto.request.UpdateExperienceRequest;
import com.profileservice.profile.dto.response.ExperienceResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for experience operations.
 */
public interface ExperienceService {

    /**
     * Returns all experience records of the authenticated user.
     * Ordered by pinned desc, currentlyWorking desc, endDate desc.
     *
     * @return list of experience responses
     */
    List<ExperienceResponse> getAllExperiences();

    /**
     * Returns a complete experience detail record (with highlights and skills).
     *
     * @param id the experience ID
     * @return the experience response
     */
    ExperienceResponse getExperienceById(UUID id);

    /**
     * Creates a new experience metadata record.
     *
     * @param request the create request
     * @return the created experience response
     */
    ExperienceResponse createExperience(CreateExperienceRequest request);

    /**
     * Partially updates an experience record.
     *
     * @param id      the experience ID
     * @param request the partial update request
     * @return the updated experience response
     */
    ExperienceResponse updateExperience(UUID id, UpdateExperienceRequest request);

    /**
     * Deletes an experience record and cascades to highlights and skills.
     *
     * @param id the experience ID
     */
    void deleteExperience(UUID id);
}
