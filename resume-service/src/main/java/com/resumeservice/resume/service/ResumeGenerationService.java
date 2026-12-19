package com.resumeservice.resume.service;

import java.util.UUID;

/**
 * Service interface for resume generation orchestrations.
 */
public interface ResumeGenerationService {

    /**
     * Prepares and triggers asynchronous resume content generation.
     *
     * @param resumeId the UUID of the target resume
     */
    void startGeneration(UUID resumeId, String jobDescription);
}
