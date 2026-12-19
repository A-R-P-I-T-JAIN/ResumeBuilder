package com.resumeservice.resume.planner;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Plan specifying length, formatting constraints, and section sizes for resume generation.
 * Built dynamically by parsing the target template's schema settings.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeGenerationPlan {

    private int maxSummaryWords;
    private int maxProjects;
    private int maxProjectHighlights;
    private int maxExperiences;
    private int maxExperienceHighlights;
    private int maxSkills;
    private int maxAchievements;
    private int maxCertifications;
}
