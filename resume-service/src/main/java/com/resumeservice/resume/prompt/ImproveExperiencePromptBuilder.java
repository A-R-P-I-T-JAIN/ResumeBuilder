package com.resumeservice.resume.prompt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeservice.resume.exception.PromptGenerationException;
import com.resumeservice.resume.model.Prompt;
import com.resumeservice.resume.model.ResumeExperience;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Prompt builder dedicated to improving experience details/highlights.
 */
@Component
public class ImproveExperiencePromptBuilder {

    private static final Logger log = LoggerFactory.getLogger(ImproveExperiencePromptBuilder.class);
    private final ObjectMapper objectMapper;

    public ImproveExperiencePromptBuilder(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Builds the experience improvement prompt.
     *
     * @param experience     the experience record to optimize
     * @param jobDescription optional target job description
     * @return prompt instructions
     */
    public Prompt build(ResumeExperience experience, String jobDescription) {
        log.debug("Building prompt for experience optimization");
        try {
            String systemPrompt = """
                    You are an expert technical resume writer.
                    Your task is to optimize the details and highlights of the provided experience record.
                    Focus on action-oriented bullet points, measurable impact, and align skills to the role.
                    Return ONLY the structured JSON output matching the ResumeExperience schema.
                    Do not include comments, annotations, or markdown fences.
                    """;

            StringBuilder userPrompt = new StringBuilder();
            userPrompt.append("Current Experience data:\n");
            userPrompt.append(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(experience));

            if (jobDescription != null && !jobDescription.isBlank()) {
                userPrompt.append("\n\nTailor the experience content for this target job description:\n");
                userPrompt.append(jobDescription);
            }

            userPrompt.append("\n\nReturn the updated experience details wrapped in the requested JSON structure.");

            return Prompt.builder()
                    .systemPrompt(systemPrompt)
                    .userPrompt(userPrompt.toString())
                    .build();
        } catch (Exception e) {
            log.error("Failed to build prompt for experience optimization: {}", e.getMessage(), e);
            throw new PromptGenerationException("Failed to generate experience optimization prompt: " + e.getMessage());
        }
    }
}
