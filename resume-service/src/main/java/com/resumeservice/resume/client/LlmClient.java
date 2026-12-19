package com.resumeservice.resume.client;

import com.resumeservice.resume.model.AtsAnalysis;
import com.resumeservice.resume.model.Prompt;
import com.resumeservice.resume.model.ResumeContent;
import com.resumeservice.resume.model.ResumeExperience;
import com.resumeservice.resume.model.ResumeProject;

/**
 * Interface representing the language model client contract.
 * Exposes methods for resume generation, section optimizations, and ATS analyses.
 */
public interface LlmClient {

    String generate(String prompt);

    ResumeContent generateResume(Prompt prompt);

    /**
     * Optimizes a resume summary based on prompt instructions.
     */
    ResumeContent improveSummary(Prompt prompt);

    /**
     * Optimizes a project details block based on prompt instructions.
     */
    ResumeProject improveProject(Prompt prompt);

    /**
     * Optimizes an experience details block based on prompt instructions.
     */
    ResumeExperience improveExperience(Prompt prompt);

    /**
     * Fully optimizes the entire resume content block matching prompt instructions.
     */
    ResumeContent optimizeResume(Prompt prompt);

    /**
     * Performs an ATS score evaluation and analysis on the resume content.
     */
    AtsAnalysis analyzeResume(Prompt prompt);
}
