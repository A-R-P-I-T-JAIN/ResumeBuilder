package com.resumeservice.resume.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Model representing prompt configuration payloads sent to the LLM Client.
 * Divides prompt into distinct System instructions and User content datasets.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prompt {

    private String systemPrompt;
    private String userPrompt;
}
