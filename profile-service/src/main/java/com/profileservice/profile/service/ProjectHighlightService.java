package com.profileservice.profile.service;

import com.profileservice.profile.dto.request.CreateHighlightRequest;
import com.profileservice.profile.dto.request.UpdateHighlightRequest;
import com.profileservice.profile.dto.response.ProjectHighlightResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for project highlight operations.
 */
public interface ProjectHighlightService {

    /**
     * Returns all highlights for a project ordered by displayOrder.
     *
     * @param projectId the project ID
     * @return list of highlight responses
     */
    List<ProjectHighlightResponse> getHighlightsByProjectId(UUID projectId);

    /**
     * Creates a new highlight for a project.
     *
     * @param projectId the project ID
     * @param request   the create highlight request
     * @return the created highlight response
     */
    ProjectHighlightResponse createHighlight(UUID projectId, CreateHighlightRequest request);

    /**
     * Partially updates a highlight.
     *
     * @param highlightId the highlight ID
     * @param request     the update request with optional fields
     * @return the updated highlight response
     */
    ProjectHighlightResponse updateHighlight(UUID highlightId, UpdateHighlightRequest request);

    /**
     * Deletes a highlight.
     *
     * @param highlightId the highlight ID
     */
    void deleteHighlight(UUID highlightId);
}
