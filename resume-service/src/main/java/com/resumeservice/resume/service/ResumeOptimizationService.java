package com.resumeservice.resume.service;

import com.resumeservice.resume.dto.response.ResumeResponse;
import com.resumeservice.resume.model.AtsAnalysis;

import java.util.UUID;

/**
 * Service interface for resume content optimizations and ATS matching scans.
 */
public interface ResumeOptimizationService {

    /**
     * Optimizes only the summary text block.
     *
     * @param resumeId       the target resume ID
     * @param jobDescription optional job description
     * @return the updated resume details
     */
    ResumeResponse optimizeSummary(UUID resumeId, String jobDescription);

    /**
     * Optimizes a single project section details block at the specified list index.
     *
     * @param resumeId       the target resume ID
     * @param projectIndex   the list index of the project
     * @param jobDescription optional job description
     * @return the updated resume details
     */
    ResumeResponse optimizeProject(UUID resumeId, int projectIndex, String jobDescription);

    /**
     * Optimizes a single experience section details block at the specified list index.
     *
     * @param resumeId        the target resume ID
     * @param experienceIndex the list index of the experience
     * @param jobDescription  optional job description
     * @return the updated resume details
     */
    ResumeResponse optimizeExperience(UUID resumeId, int experienceIndex, String jobDescription);

    /**
     * Fully optimizes all resume content fields matching a target job description.
     *
     * @param resumeId       the target resume ID
     * @param jobDescription the target job description
     * @return the updated resume details
     */
    ResumeResponse optimizeEntireResume(UUID resumeId, String jobDescription);

    /**
     * Performs an ATS score scanning and matching evaluation.
     *
     * @param resumeId       the target resume ID
     * @param jobDescription the target job description
     * @return the ATS analysis details
     */
    AtsAnalysis analyzeResume(UUID resumeId, String jobDescription);
}
