package com.resumeservice.resume.prompt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeservice.resume.exception.PromptGenerationException;
import com.resumeservice.resume.model.Prompt;
import com.resumeservice.resume.model.ResumeContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Prompt builder dedicated to generating prompt instructions for ATS matching scan and keyword analyses.
 */
@Component
public class AtsAnalysisPromptBuilder {

    private static final Logger log = LoggerFactory.getLogger(AtsAnalysisPromptBuilder.class);
    private final ObjectMapper objectMapper;

    public AtsAnalysisPromptBuilder(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Builds the ATS scanning and score evaluation prompt.
     *
     * @param content        the resume content to scan
     * @param jobDescription the target job description to match against
     * @return prompt instructions
     */
    public Prompt build(ResumeContent content, String jobDescription) {
        log.debug("Building prompt for ATS evaluation analysis");
        try {
            String systemPrompt = """
                    You are an expert technical recruiter and ATS parser.
                    Evaluate the provided resume content against the target job description.
                    Analyze keyword matches, strengths, gaps, and output an overall alignment score (0 to 100).
                    Return ONLY the structured JSON output matching the AtsAnalysis schema:
                    - score (integer)
                    - missingKeywords (list of strings)
                    - strengths (list of strings)
                    - recommendations (list of strings)
                    Do not add comments, HTML, or explanations outside the JSON response.
                    """;

            StringBuilder userPrompt = new StringBuilder();
            userPrompt.append("Resume Content:\n");
            userPrompt.append(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(content));
            userPrompt.append("\n\nTarget Job Description:\n");
            userPrompt.append(jobDescription);
            userPrompt.append("\n\nPerform the ATS analysis and return the results in the requested JSON structure.");

            return Prompt.builder()
                    .systemPrompt(systemPrompt)
                    .userPrompt(userPrompt.toString())
                    .build();
        } catch (Exception e) {
            log.error("Failed to build prompt for ATS analysis: {}", e.getMessage(), e);
            throw new PromptGenerationException("Failed to generate ATS analysis prompt: " + e.getMessage());
        }
    }
}
