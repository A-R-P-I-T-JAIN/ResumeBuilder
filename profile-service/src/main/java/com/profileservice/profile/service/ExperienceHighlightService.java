package com.profileservice.profile.service;

import com.profileservice.profile.dto.request.CreateExperienceHighlightRequest;
import com.profileservice.profile.dto.request.UpdateExperienceHighlightRequest;
import com.profileservice.profile.dto.response.ExperienceHighlightResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for experience highlights operations.
 */
public interface ExperienceHighlightService {

    /**
     * Returns all highlights for an experience ordered by displayOrder.
     *
     * @param experienceId the experience ID
     * @return list of experience highlight responses
     */
    List<ExperienceHighlightResponse> getHighlightsByExperienceId(UUID experienceId);

    /**
     * Adds a highlight to an experience record.
     *
     * @param experienceId the experience ID
     * @param request      the create request
     * @return the created highlight response
     */
    ExperienceHighlightResponse createHighlight(UUID experienceId, CreateExperienceHighlightRequest request);

    /**
     * Partially updates a highlight.
     *
     * @param highlightId the highlight ID
     * @param request     the partial update request
     * @return the updated highlight response
     */
    ExperienceHighlightResponse updateHighlight(UUID highlightId, UpdateExperienceHighlightRequest request);

    /**
     * Deletes a highlight.
     *
     * @param highlightId the highlight ID
     */
    void deleteHighlight(UUID highlightId);
}
