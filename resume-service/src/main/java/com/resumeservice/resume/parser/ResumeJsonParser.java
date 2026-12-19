package com.resumeservice.resume.parser;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeservice.resume.model.ResumeContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Utility component responsible for cleaning, validating, and parsing
 * raw JSON output returned by LLM generation tasks into ResumeContent DTO.
 */
@Component
public class ResumeJsonParser {

    private static final Logger log = LoggerFactory.getLogger(ResumeJsonParser.class);

    private final ObjectMapper objectMapper;

    public ResumeJsonParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Parses, validates, and cleans LLM-returned JSON strings into ResumeContent DTO.
     * Removes markdown code block fences if present.
     *
     * @param rawJson the raw string to parse
     * @return the parsed ResumeContent DTO
     * @throws IllegalArgumentException if the string is not valid JSON or parsing fails
     */
    public ResumeContent parse(String rawJson) {
        if (rawJson == null || rawJson.isBlank()) {
            throw new IllegalArgumentException("JSON string cannot be empty");
        }

        String cleaned = cleanMarkdownFences(rawJson);

        try {
            ResumeContent content = objectMapper.readValue(cleaned, ResumeContent.class);
            log.debug("JSON parsed and validated into ResumeContent DTO successfully");
            return content;
        } catch (Exception e) {
            log.warn("Failed to parse or validate JSON: {}", e.getMessage());
            throw new IllegalArgumentException("Invalid ResumeContent JSON format: " + e.getMessage(), e);
        }
    }

    /**
     * Helper method to strip markdown fences (e.g. ```json ... ```) from strings.
     */
    private String cleanMarkdownFences(String raw) {
        String cleaned = raw.trim();

        if (cleaned.startsWith("```")) {
            // Strip starting fence
            int newlineIndex = cleaned.indexOf('\n');
            if (newlineIndex != -1) {
                cleaned = cleaned.substring(newlineIndex + 1);
            } else {
                cleaned = cleaned.substring(3);
            }

            // Strip ending fence
            if (cleaned.endsWith("```")) {
                cleaned = cleaned.substring(0, cleaned.length() - 3);
            }
        }

        return cleaned.trim();
    }
}
