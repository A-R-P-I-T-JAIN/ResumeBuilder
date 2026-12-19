package com.resumeservice.resume.prompt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeservice.resume.dto.client.MasterProfileResponse;
import com.resumeservice.resume.exception.PromptGenerationException;
import com.resumeservice.resume.model.Prompt;
import com.resumeservice.resume.planner.ResumeGenerationPlan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Prompt builder dedicated to generating prompts for the full resume creation task.
 */
@Component
public class GenerateResumePromptBuilder {

    private static final Logger log = LoggerFactory.getLogger(GenerateResumePromptBuilder.class);

    private final ObjectMapper objectMapper;

    public GenerateResumePromptBuilder(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Builds the System and User prompts for AI resume generation.
     *
     * @param profile        the master profile response data containing user records
     * @param plan           the generation limits plan
     * @param jobDescription optional job description to tailor the content
     * @return the Prompt containing instructions and serialized user data
     * @throws PromptGenerationException if serialization fails
     */
    public Prompt build(MasterProfileResponse profile, ResumeGenerationPlan plan, String jobDescription) {
        log.info("Formulating System and User prompts for LLM resume generation");

        try {
            // System Prompt
            String systemPrompt = """
                    You are an expert technical resume writer.
                    Your goal is to extract, filter, and adapt the user's master career profile data into a tailored, professional resume.
                    Return ONLY structured JSON output matching the requested schema.
                    Never return markdown blocks (e.g. do not wrap the JSON output in ```json ... ```).
                    Never return HTML.
                    Never return CSS.
                    Never return LaTeX.
                    Never explain anything.
                    Never include comments.
                    Output only the JSON document itself.
                    """;

            // User Prompt
            StringBuilder userPromptBuilder = new StringBuilder();
            userPromptBuilder.append("Here is the User's Master Career Profile data:\n");
            userPromptBuilder.append(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(profile));
            userPromptBuilder.append("\n\nHere is the Resume Generation Plan outlining constraints and limits:\n");
            userPromptBuilder.append(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(plan));

            if (jobDescription != null && !jobDescription.isBlank()) {
                userPromptBuilder.append("\n\nPlease tailor this resume content to match the following target Job Description:\n");
                userPromptBuilder.append(jobDescription);
            }

            userPromptBuilder.append("\n\nPlease select and format the user's details to match these criteria. Return the result in the requested JSON structure.");

            log.info("System and User prompts built successfully");
            return Prompt.builder()
                    .systemPrompt(systemPrompt)
                    .userPrompt(userPromptBuilder.toString())
                    .build();
        } catch (Exception e) {
            log.error("Failed to build prompting structures due to serialization error: {}", e.getMessage(), e);
            throw new PromptGenerationException("Failed to generate resume prompt: " + e.getMessage());
        }
    }
}
