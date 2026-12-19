package com.resumeservice.resume.prompt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeservice.resume.exception.PromptGenerationException;
import com.resumeservice.resume.model.Prompt;
import com.resumeservice.resume.model.ResumeContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Prompt builder dedicated to fully optimizing the entire resume content block against a job description.
 */
@Component
public class OptimizeResumePromptBuilder {

    private static final Logger log = LoggerFactory.getLogger(OptimizeResumePromptBuilder.class);
    private final ObjectMapper objectMapper;

    public OptimizeResumePromptBuilder(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Builds the full resume optimization prompt.
     *
     * @param content        the current resume content
     * @param jobDescription the target job description to match
     * @return prompt instructions
     */
    public Prompt build(ResumeContent content, String jobDescription) {
        log.debug("Building prompt for full resume optimization");
        try {
            String systemPrompt = """
                    You are an expert technical resume writer.
                    Your task is to fully optimize and align all resume sections (summary, projects, experience, skills, etc.) to match the target job description.
                    Extract key keywords, adjust bullet points to stress requested technologies, and rewrite the summary.
                    Return ONLY the structured JSON output matching the full ResumeContent schema.
                    Do not write code blocks, comments, or explanations outside the JSON payload.
                    """;

            StringBuilder userPrompt = new StringBuilder();
            userPrompt.append("Current Resume Content:\n");
            userPrompt.append(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(content));
            userPrompt.append("\n\nTarget Job Description:\n");
            userPrompt.append(jobDescription);
            userPrompt.append("\n\nReturn the fully optimized ResumeContent in the requested JSON structure.");

            return Prompt.builder()
                    .systemPrompt(systemPrompt)
                    .userPrompt(userPrompt.toString())
                    .build();
        } catch (Exception e) {
            log.error("Failed to build prompt for full resume optimization: {}", e.getMessage(), e);
            throw new PromptGenerationException("Failed to generate full resume optimization prompt: " + e.getMessage());
        }
    }
}
