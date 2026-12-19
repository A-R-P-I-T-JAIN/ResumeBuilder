package com.resumeservice.resume.prompt;

import com.resumeservice.resume.model.ResumeContent;
import org.springframework.stereotype.Component;

/**
 * Prompt builder dedicated to generating cover letters matching resume content.
 */
@Component
public class GenerateCoverLetterPromptBuilder {

    /**
     * Builds the cover letter generation prompt.
     *
     * @param resumeContent the resume content details
     * @param jobDescription the target job description
     * @return prompt instructions
     */
    public String build(ResumeContent resumeContent, String jobDescription) {
        return "Generate cover letter prompt structure placeholder.";
    }
}
