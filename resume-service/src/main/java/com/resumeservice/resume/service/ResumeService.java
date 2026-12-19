package com.resumeservice.resume.service;

import com.resumeservice.resume.dto.request.CreateResumeRequest;
import com.resumeservice.resume.dto.request.UpdateResumeRequest;
import com.resumeservice.resume.dto.response.ResumeResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for resume operations.
 */
public interface ResumeService {

    /**
     * Retrieves all resumes owned by the current authenticated user.
     *
     * @return list of resume responses
     */
    List<ResumeResponse> getAllResumes();

    /**
     * Retrieves a single resume by its ID.
     *
     * @param id the resume ID
     * @return the resume response
     * @throws com.resumeservice.resume.exception.ResourceNotFoundException if not found or not owned
     */
    ResumeResponse getResumeById(UUID id);

    /**
     * Creates an empty resume for the current authenticated user.
     *
     * @param request the create request containing title and templateId
     * @return the created resume response
     * @throws IllegalArgumentException if the template is not found or is inactive
     */
    ResumeResponse createResume(CreateResumeRequest request);

    /**
     * Updates the title of an existing resume owned by the current authenticated user.
     *
     * @param id      the resume ID
     * @param request the update request containing the new title
     * @return the updated resume response
     */
    ResumeResponse updateResumeTitle(UUID id, UpdateResumeRequest request);

    /**
     * Soft-deletes a resume by setting its status to ARCHIVED.
     *
     * @param id the resume ID
     */
    void archiveResume(UUID id);

    /**
     * Retrieves the generation status of a specific resume.
     *
     * @param id the resume ID
     * @return the resume status details
     */
    com.resumeservice.resume.dto.response.ResumeStatusResponse getResumeStatus(UUID id);
}
