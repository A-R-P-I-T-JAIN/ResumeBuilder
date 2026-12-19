package com.resumeservice.resume.planner;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Planner responsible for parsing a template schema and building a ResumeGenerationPlan.
 */
@Component
public class ResumeGenerationPlanner {

    private static final Logger log = LoggerFactory.getLogger(ResumeGenerationPlanner.class);

    private final ObjectMapper objectMapper;

    public ResumeGenerationPlanner(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Parses the template schemaJson and extracts maximum limits for sections.
     * Reverts to safe defaults if properties are missing or schema parsing fails.
     *
     * @param schemaJson the raw schema JSON string from the template
     * @return the resolved generation plan
     */
    public ResumeGenerationPlan plan(String schemaJson) {
        log.info("Generating planning schema rules from template layout");

        // Safe Defaults
        int maxSummaryWords = 100;
        int maxProjects = 3;
        int maxProjectHighlights = 4;
        int maxExperiences = 3;
        int maxExperienceHighlights = 5;
        int maxSkills = 15;
        int maxAchievements = 5;
        int maxCertifications = 5;

        if (schemaJson != null && !schemaJson.isBlank()) {
            try {
                JsonNode root = objectMapper.readTree(schemaJson);
                JsonNode limits = root.path("limits");

                if (!limits.isMissingNode()) {
                    maxSummaryWords = limits.path("summaryWords").asInt(maxSummaryWords);
                    maxProjects = limits.path("maxProjects").asInt(maxProjects);
                    maxProjectHighlights = limits.path("maxProjectHighlights").asInt(maxProjectHighlights);
                    maxExperiences = limits.path("maxExperience").asInt(maxExperiences);
                    maxExperienceHighlights = limits.path("maxExperienceHighlights").asInt(maxExperienceHighlights);
                    maxSkills = limits.path("maxSkills").asInt(maxSkills);
                    maxAchievements = limits.path("maxAchievements").asInt(maxAchievements);
                    maxCertifications = limits.path("maxCertifications").asInt(maxCertifications);
                    log.debug("Successfully read constraints from template limits schema");
                }
            } catch (Exception e) {
                log.warn("Failed to parse template schemaJson, applying default limits. Error: {}", e.getMessage());
            }
        }

        ResumeGenerationPlan plan = ResumeGenerationPlan.builder()
                .maxSummaryWords(maxSummaryWords)
                .maxProjects(maxProjects)
                .maxProjectHighlights(maxProjectHighlights)
                .maxExperiences(maxExperiences)
                .maxExperienceHighlights(maxExperienceHighlights)
                .maxSkills(maxSkills)
                .maxAchievements(maxAchievements)
                .maxCertifications(maxCertifications)
                .build();

        log.info("Generation plan built: summaryWords={}, projects={}, experiences={}",
                plan.getMaxSummaryWords(), plan.getMaxProjects(), plan.getMaxExperiences());
        return plan;
    }
}
