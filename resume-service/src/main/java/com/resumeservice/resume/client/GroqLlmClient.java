package com.resumeservice.resume.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeservice.resume.exception.LlmGenerationException;
import com.resumeservice.resume.model.AtsAnalysis;
import com.resumeservice.resume.model.Prompt;
import com.resumeservice.resume.model.ResumeContent;
import com.resumeservice.resume.model.ResumeExperience;
import com.resumeservice.resume.model.ResumeProject;
import com.resumeservice.resume.parser.ResumeJsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Implementation of LlmClient utilizing Spring AI ChatModel
 * connected to Groq's OpenAI-compatible API endpoint.
 * Supports Spring AI Structured Output with fallback manual parsing.
 */
@Component
public class GroqLlmClient implements LlmClient {

    private static final Logger log = LoggerFactory.getLogger(GroqLlmClient.class);

    private final ChatModel chatModel;
    private final ResumeJsonParser fallbackParser;
    private final ObjectMapper objectMapper;

    private final String model;
    private final double temperature;
    private final int maxTokens;

    public GroqLlmClient(ChatModel chatModel,
                         ResumeJsonParser fallbackParser,
                         ObjectMapper objectMapper,
                         @Value("${groq.model}") String model,
                         @Value("${groq.temperature}") double temperature,
                         @Value("${groq.max-tokens}") int maxTokens) {
        this.chatModel = chatModel;
        this.fallbackParser = fallbackParser;
        this.objectMapper = objectMapper;
        this.model = model;
        this.temperature = temperature;
        this.maxTokens = maxTokens;
    }

    @Override
    public String generate(String prompt) {
        log.debug("Sending generation request to Groq LLM client");
        try {
            String response = chatModel.call(prompt);
            log.debug("Received successful response from Groq LLM client");
            return response;
        } catch (Exception e) {
            log.error("Failed to generate response using Spring AI Groq LLM client: {}", e.getMessage(), e);
            throw new LlmGenerationException("LLM generation failure: " + e.getMessage(), e);
        }
    }

    @Override
    public ResumeContent generateResume(Prompt prompt) {
        return callAndParse(prompt, ResumeContent.class);
    }

    @Override
    public ResumeContent improveSummary(Prompt prompt) {
        return callAndParse(prompt, ResumeContent.class);
    }

    @Override
    public ResumeProject improveProject(Prompt prompt) {
        return callAndParse(prompt, ResumeProject.class);
    }

    @Override
    public ResumeExperience improveExperience(Prompt prompt) {
        return callAndParse(prompt, ResumeExperience.class);
    }

    @Override
    public ResumeContent optimizeResume(Prompt prompt) {
        return callAndParse(prompt, ResumeContent.class);
    }

    @Override
    public AtsAnalysis analyzeResume(Prompt prompt) {
        return callAndParse(prompt, AtsAnalysis.class);
    }

    /**
     * Executes LLM structured call and converts response to target class type.
     */
    private <T> T callAndParse(Prompt prompt, Class<T> targetClass) {
        log.info("Groq Request Started: model={}, class={}", model, targetClass.getSimpleName());

        BeanOutputConverter<T> converter = new BeanOutputConverter<>(targetClass);
        String formatInstructions = converter.getFormat();

        // Build messages
        SystemMessage systemMessage = new SystemMessage(prompt.getSystemPrompt());
        UserMessage userMessage = new UserMessage(prompt.getUserPrompt() + "\n\nFormat instructions: " + formatInstructions);

        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(model)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .build();

        org.springframework.ai.chat.prompt.Prompt springAiPrompt = new org.springframework.ai.chat.prompt.Prompt(
                List.of(systemMessage, userMessage),
                options
        );

        String rawContent = "";
        try {
            ChatResponse chatResponse = chatModel.call(springAiPrompt);
            log.info("Groq Response Received");

            if (chatResponse == null || chatResponse.getResult() == null || chatResponse.getResult().getOutput() == null) {
                throw new LlmGenerationException("Empty response received from LLM model");
            }

            rawContent = chatResponse.getResult().getOutput().getText();

            // 1. Try Structured Output converter first
            try {
                T content = converter.convert(rawContent);
                log.info("Structured Output Parsed");
                return content;
            } catch (Exception parseException) {
                log.warn("Spring AI Structured Output parsing failed for type {}: {}. Reverting to fallback parser.",
                        targetClass.getSimpleName(), parseException.getMessage());

                // 2. Try Fallback JSON clean and parse
                String cleaned = cleanMarkdownFences(rawContent);
                T content = objectMapper.readValue(cleaned, targetClass);
                log.info("Fallback Parser Used");
                return content;
            }
        } catch (Exception e) {
            log.error("Generation Failed for type {}: failed to communicate with Groq API or extract output: {}",
                    targetClass.getSimpleName(), e.getMessage(), e);
            throw new LlmGenerationException("Failed to generate and map structured content: " + e.getMessage(), e);
        }
    }

    private String cleanMarkdownFences(String raw) {
        String cleaned = raw.trim();
        if (cleaned.startsWith("```")) {
            int newlineIndex = cleaned.indexOf('\n');
            if (newlineIndex != -1) {
                cleaned = cleaned.substring(newlineIndex + 1);
            } else {
                cleaned = cleaned.substring(3);
            }
            if (cleaned.endsWith("```")) {
                cleaned = cleaned.substring(0, cleaned.length() - 3);
            }
        }
        return cleaned.trim();
    }
}
