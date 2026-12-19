package com.profileservice.profile.service;

import com.profileservice.profile.dto.request.CreateEducationRequest;
import com.profileservice.profile.dto.request.UpdateEducationRequest;
import com.profileservice.profile.dto.response.EducationResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for education record operations.
 */
public interface EducationService {

    /**
     * Retrieves all education records for the current authenticated user,
     * ordered by end date descending.
     *
     * @return list of education responses
     */
    List<EducationResponse> getAllEducation();

    /**
     * Creates a new education record for the current authenticated user.
     *
     * @param request the create education request
     * @return the created education response
     */
    EducationResponse createEducation(CreateEducationRequest request);

    /**
     * Partially updates an education record owned by the current authenticated user.
     *
     * @param id      the education record ID
     * @param request the update request with optional fields
     * @return the updated education response
     */
    EducationResponse updateEducation(UUID id, UpdateEducationRequest request);

    /**
     * Deletes an education record owned by the current authenticated user.
     *
     * @param id the education record ID
     */
    void deleteEducation(UUID id);
}
