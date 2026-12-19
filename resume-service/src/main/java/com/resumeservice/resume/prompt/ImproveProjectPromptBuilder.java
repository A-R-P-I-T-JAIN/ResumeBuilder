package com.resumeservice.resume.prompt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeservice.resume.exception.PromptGenerationException;
import com.resumeservice.resume.model.Prompt;
import com.resumeservice.resume.model.ResumeProject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Prompt builder dedicated to improving project descriptions/highlights.
 */
@Component
public class ImproveProjectPromptBuilder {

    private static final Logger log = LoggerFactory.getLogger(ImproveProjectPromptBuilder.class);
    private final ObjectMapper objectMapper;

    public ImproveProjectPromptBuilder(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Builds the project improvement prompt.
     *
     * @param project        the project details to optimize
     * @param jobDescription optional target job description
     * @return prompt instructions
     */
    public Prompt build(ResumeProject project, String jobDescription) {
        log.debug("Building prompt for project optimization");
        try {
            String systemPrompt = """
                    You are an expert technical resume writer.
                    Your task is to optimize the details and highlights of the provided project.
                    Enhance the phrasing using action verbs, impact metrics, and clarify technical complexity.
                    Return ONLY the structured JSON output matching the ResumeProject schema.
                    Do not include explanations, comments, or markdown fences.
                    """;

            StringBuilder userPrompt = new StringBuilder();
            userPrompt.append("Current Project data:\n");
            userPrompt.append(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(project));

            if (jobDescription != null && !jobDescription.isBlank()) {
                userPrompt.append("\n\nTailor the project content for the target job description:\n");
                userPrompt.append(jobDescription);
            }

            userPrompt.append("\n\nReturn the updated project details wrapped in the requested JSON structure.");

            return Prompt.builder()
                    .systemPrompt(systemPrompt)
                    .userPrompt(userPrompt.toString())
                    .build();
        } catch (Exception e) {
            log.error("Failed to build prompt for project optimization: {}", e.getMessage(), e);
            throw new PromptGenerationException("Failed to generate project optimization prompt: " + e.getMessage());
        }
    }
}
