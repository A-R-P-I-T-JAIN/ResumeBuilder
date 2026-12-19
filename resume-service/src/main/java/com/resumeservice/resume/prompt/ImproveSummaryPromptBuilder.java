package com.resumeservice.resume.prompt;

import com.resumeservice.resume.model.Prompt;
import org.springframework.stereotype.Component;

/**
 * Prompt builder dedicated to improving summary statements.
 */
@Component
public class ImproveSummaryPromptBuilder {

    /**
     * Builds the summary improvement prompt.
     *
     * @param currentSummary the current resume summary
     * @param jobDescription optional target job description
     * @return prompt instructions
     */
    public Prompt build(String currentSummary, String jobDescription) {
        String systemPrompt = """
                You are an expert technical resume writer.
                Your task is to optimize the user's professional summary.
                Enhance the phrasing, flow, and highlight relevant achievements.
                Ensure you return only the structured JSON output with the updated summary.
                Do not include markdown code block fences, explanations, comments, or additional text.
                """;

        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("Current summary:\n").append(currentSummary);

        if (jobDescription != null && !jobDescription.isBlank()) {
            userPrompt.append("\n\nTailor the summary for this target job description:\n").append(jobDescription);
        }

        userPrompt.append("\n\nReturn the improved summary wrapped in the requested JSON structure.");

        return Prompt.builder()
                .systemPrompt(systemPrompt)
                .userPrompt(userPrompt.toString())
                .build();
    }
}
