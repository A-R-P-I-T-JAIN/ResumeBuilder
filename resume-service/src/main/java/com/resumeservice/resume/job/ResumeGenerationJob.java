package com.resumeservice.resume.job;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeservice.resume.client.LlmClient;
import com.resumeservice.resume.client.ProfileServiceClient;
import com.resumeservice.resume.dto.client.MasterProfileResponse;
import com.resumeservice.resume.entity.Resume;
import com.resumeservice.resume.entity.ResumeStatus;
import com.resumeservice.resume.entity.ResumeTemplate;
import com.resumeservice.resume.exception.ResourceNotFoundException;
import com.resumeservice.resume.exception.UnauthorizedAccessException;
import com.resumeservice.resume.model.Prompt;
import com.resumeservice.resume.model.ResumeContent;
import com.resumeservice.resume.planner.ResumeGenerationPlan;
import com.resumeservice.resume.planner.ResumeGenerationPlanner;
import com.resumeservice.resume.prompt.GenerateResumePromptBuilder;
import com.resumeservice.resume.repository.ResumeRepository;
import com.resumeservice.resume.repository.ResumeTemplateRepository;
import com.resumeservice.resume.validator.ResumeContentValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Background job class executing the asynchronous resume generation pipeline using Groq and Spring AI.
 */
@Component
public class ResumeGenerationJob {

    private static final Logger log = LoggerFactory.getLogger(ResumeGenerationJob.class);

    private final ResumeRepository resumeRepository;
    private final ResumeTemplateRepository templateRepository;
    private final ProfileServiceClient profileServiceClient;
    private final ResumeGenerationPlanner generationPlanner;
    private final GenerateResumePromptBuilder promptBuilder;
    private final LlmClient llmClient;
    private final ResumeContentValidator contentValidator;
    private final ObjectMapper objectMapper;

    public ResumeGenerationJob(ResumeRepository resumeRepository,
                               ResumeTemplateRepository templateRepository,
                               ProfileServiceClient profileServiceClient,
                               ResumeGenerationPlanner generationPlanner,
                               GenerateResumePromptBuilder promptBuilder,
                               LlmClient llmClient,
                               ResumeContentValidator contentValidator,
                               ObjectMapper objectMapper) {
        this.resumeRepository = resumeRepository;
        this.templateRepository = templateRepository;
        this.profileServiceClient = profileServiceClient;
        this.generationPlanner = generationPlanner;
        this.promptBuilder = promptBuilder;
        this.llmClient = llmClient;
        this.contentValidator = contentValidator;
        this.objectMapper = objectMapper;
    }

    /**
     * Executes the async generation flow.
     * NOTE: No @Transactional here — each DB operation (load, save) runs in its own
     * auto-committed transaction via Spring Data. This prevents the entire long-running
     * LLM pipeline from being wrapped in a single transaction, which would cause
     * markAsFailed to fail if the transaction was marked for rollback.
     *
     * @param resumeId the UUID of the target resume
     * @param userId   the UUID of the owner to verify ownership
     */
    @Async("resumeGenerationExecutor")
    public void executeGeneration(UUID resumeId, UUID userId, String jwtToken, String jobDescription) {
        log.info("Generation Requested: resumeId={}, userId={}, hasJd={}", resumeId, userId, (jobDescription != null && !jobDescription.isBlank()));

        try {
            // 1. Load Resume
            Resume resume = resumeRepository.findById(resumeId)
                    .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

            // Verify ownership
            if (!resume.getUserId().equals(userId)) {
                throw new UnauthorizedAccessException("Unauthorized background generation request");
            }

            // 2. Load Template
            ResumeTemplate template = templateRepository.findById(resume.getTemplateId())
                    .orElseThrow(() -> new ResourceNotFoundException("Template not found"));
            log.info("Template Loaded: id={}, name={}", template.getId(), template.getName());

            // 3. Fetch Profile (using the client with authentication context forwarding)
            MasterProfileResponse profile = profileServiceClient.exportProfile(userId, jwtToken);
            log.info("Profile Loaded for userId: {}", userId);

            // 4. Generate Plan
            ResumeGenerationPlan plan = generationPlanner.plan(template.getSchemaJson());
            log.info("Generation Plan Created");

            // 5. Build Prompt
            Prompt prompt = promptBuilder.build(profile, plan, jobDescription);
            log.info("Prompt Generated");

            // 6. Call Groq via LLM Client (includes internal logic for Structured Output & Fallback)
            ResumeContent generatedContent = llmClient.generateResume(prompt);

            // 7. Validate ResumeContent
            contentValidator.validate(generatedContent, plan);
            log.info("Validation Passed");

            // 8. Convert to JsonNode and Persist
            JsonNode resumeContentNode = objectMapper.valueToTree(generatedContent);
            resume.setResumeContent(resumeContentNode);
            resume.setStatus(ResumeStatus.COMPLETED);
            resumeRepository.save(resume);
            log.info("Resume Saved");

            log.info("Generation Completed: resumeId={}", resumeId);

        } catch (Exception e) {
            log.error("Generation Failed: resumeId={}, error={}", resumeId, e.getMessage(), e);
            markAsFailed(resumeId);
        }
    }

    /**
     * Marks the resume as FAILED in an independent transaction.
     * Uses REQUIRES_NEW propagation to ensure this commit succeeds
     * regardless of the caller's transaction state.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markAsFailed(UUID resumeId) {
        try {
            resumeRepository.findById(resumeId).ifPresent(resume -> {
                resume.setStatus(ResumeStatus.FAILED);
                resumeRepository.save(resume);
                log.info("Resume status set to FAILED: resumeId={}", resumeId);
            });
        } catch (Exception ex) {
            log.error("Failed to update resume status to FAILED for resumeId: {}", resumeId, ex);
        }
    }
}

