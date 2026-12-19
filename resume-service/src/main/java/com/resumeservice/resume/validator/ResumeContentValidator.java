package com.resumeservice.resume.validator;

import com.resumeservice.resume.exception.ResumeValidationException;
import com.resumeservice.resume.model.ResumeContent;
import com.resumeservice.resume.model.ResumeExperience;
import com.resumeservice.resume.model.ResumeProject;
import com.resumeservice.resume.model.ResumeSkill;
import com.resumeservice.resume.planner.ResumeGenerationPlan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/**
 * Validator responsible for verifying generated ResumeContent against limits and section requirements.
 */
@Component
public class ResumeContentValidator {

    private static final Logger log = LoggerFactory.getLogger(ResumeContentValidator.class);

    /**
     * Validates generated resume content against rules and template limits.
     *
     * @param content the AI-generated ResumeContent structure
     * @param plan    the plan constraints
     * @throws ResumeValidationException if validation checks fail
     */
    public void validate(ResumeContent content, ResumeGenerationPlan plan) {
        log.info("Starting validation of generated resume content");

        if (content == null) {
            throw new ResumeValidationException("Generated resume content is null");
        }

        // Required Sections: Summary
        if (content.getSummary() == null || content.getSummary().strip().isEmpty()) {
            throw new ResumeValidationException("Validation failed: Summary section is required and cannot be empty");
        }

        // Required Sections: Education (must exist and not be empty)
        if (content.getEducation() == null || content.getEducation().isEmpty()) {
            throw new ResumeValidationException("Validation failed: Education section is required and cannot be empty");
        }

        // Required Sections: Skills (must exist and not be empty)
        if (content.getSkills() == null || content.getSkills().isEmpty()) {
            throw new ResumeValidationException("Validation failed: Skills section is required and cannot be empty");
        }

        // Project Count
        if (content.getProjects() != null && content.getProjects().size() > plan.getMaxProjects()) {
            throw new ResumeValidationException(String.format("Validation failed: Projects count (%d) exceeds template limit of %d",
                    content.getProjects().size(), plan.getMaxProjects()));
        }

        // Experience Count
        if (content.getExperience() != null && content.getExperience().size() > plan.getMaxExperiences()) {
            throw new ResumeValidationException(String.format("Validation failed: Experience count (%d) exceeds template limit of %d",
                    content.getExperience().size(), plan.getMaxExperiences()));
        }

        // Project Highlight Limit
        if (content.getProjects() != null) {
            for (ResumeProject project : content.getProjects()) {
                if (project.getSelectedHighlights() != null && project.getSelectedHighlights().size() > plan.getMaxProjectHighlights()) {
                    throw new ResumeValidationException(String.format("Validation failed: Project '%s' highlights count (%d) exceeds template limit of %d",
                            project.getTitle(), project.getSelectedHighlights().size(), plan.getMaxProjectHighlights()));
                }
            }
        }

        // Experience Highlight Limit
        if (content.getExperience() != null) {
            for (ResumeExperience exp : content.getExperience()) {
                if (exp.getSelectedHighlights() != null && exp.getSelectedHighlights().size() > plan.getMaxExperienceHighlights()) {
                    throw new ResumeValidationException(String.format("Validation failed: Experience at '%s' highlights count (%d) exceeds template limit of %d",
                            exp.getCompany(), exp.getSelectedHighlights().size(), plan.getMaxExperienceHighlights()));
                }
            }
        }

        // Skills count limit
        if (content.getSkills().size() > plan.getMaxSkills()) {
            throw new ResumeValidationException(String.format("Validation failed: Skills count (%d) exceeds template limit of %d",
                    content.getSkills().size(), plan.getMaxSkills()));
        }

        // Duplicate Skills Check
        Set<String> skillNames = new HashSet<>();
        for (ResumeSkill skill : content.getSkills()) {
            if (skill.getName() == null || skill.getName().strip().isEmpty()) {
                throw new ResumeValidationException("Validation failed: Skill name cannot be empty");
            }
            String normalizedName = skill.getName().toLowerCase().strip();
            if (skillNames.contains(normalizedName)) {
                throw new ResumeValidationException(String.format("Validation failed: Duplicate skill '%s' detected", skill.getName()));
            }
            skillNames.add(normalizedName);
        }

        // Achievements count limit
        if (content.getAchievements() != null && content.getAchievements().size() > plan.getMaxAchievements()) {
            throw new ResumeValidationException(String.format("Validation failed: Achievements count (%d) exceeds template limit of %d",
                    content.getAchievements().size(), plan.getMaxAchievements()));
        }

        // Certifications count limit
        if (content.getCertifications() != null && content.getCertifications().size() > plan.getMaxCertifications()) {
            throw new ResumeValidationException(String.format("Validation failed: Certifications count (%d) exceeds template limit of %d",
                    content.getCertifications().size(), plan.getMaxCertifications()));
        }

        log.info("Validation Passed: Generated resume content matches all criteria");
    }
}
