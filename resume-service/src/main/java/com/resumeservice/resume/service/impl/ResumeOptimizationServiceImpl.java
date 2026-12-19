package com.resumeservice.resume.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeservice.resume.client.LlmClient;
import com.resumeservice.resume.constant.AppConstants;
import com.resumeservice.resume.dto.response.ResumeResponse;
import com.resumeservice.resume.entity.Resume;
import com.resumeservice.resume.entity.ResumeTemplate;
import com.resumeservice.resume.exception.ResourceNotFoundException;
import com.resumeservice.resume.exception.UnauthorizedAccessException;
import com.resumeservice.resume.mapper.ResumeMapper;
import com.resumeservice.resume.merger.ResumeContentMerger;
import com.resumeservice.resume.model.AtsAnalysis;
import com.resumeservice.resume.model.Prompt;
import com.resumeservice.resume.model.ResumeContent;
import com.resumeservice.resume.model.ResumeExperience;
import com.resumeservice.resume.model.ResumeProject;
import com.resumeservice.resume.planner.ResumeGenerationPlan;
import com.resumeservice.resume.planner.ResumeGenerationPlanner;
import com.resumeservice.resume.prompt.AtsAnalysisPromptBuilder;
import com.resumeservice.resume.prompt.ImproveExperiencePromptBuilder;
import com.resumeservice.resume.prompt.ImproveProjectPromptBuilder;
import com.resumeservice.resume.prompt.ImproveSummaryPromptBuilder;
import com.resumeservice.resume.prompt.OptimizeResumePromptBuilder;
import com.resumeservice.resume.repository.ResumeRepository;
import com.resumeservice.resume.repository.ResumeTemplateRepository;
import com.resumeservice.resume.security.CurrentUserProvider;
import com.resumeservice.resume.service.ResumeOptimizationService;
import com.resumeservice.resume.validator.ResumeContentValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Implementation of ResumeOptimizationService.
 * Coordinates loading, prompting, calling structured LLM client, merging updates, validation, and saving.
 */
@Service
public class ResumeOptimizationServiceImpl implements ResumeOptimizationService {

    private static final Logger log = LoggerFactory.getLogger(ResumeOptimizationServiceImpl.class);

    private final ResumeRepository resumeRepository;
    private final ResumeTemplateRepository templateRepository;
    private final CurrentUserProvider currentUserProvider;
    private final LlmClient llmClient;
    private final ResumeGenerationPlanner generationPlanner;
    private final ResumeContentMerger contentMerger;
    private final ResumeContentValidator contentValidator;
    private final ObjectMapper objectMapper;

    // Prompt builders
    private final ImproveSummaryPromptBuilder summaryPromptBuilder;
    private final ImproveProjectPromptBuilder projectPromptBuilder;
    private final ImproveExperiencePromptBuilder experiencePromptBuilder;
    private final OptimizeResumePromptBuilder optimizePromptBuilder;
    private final AtsAnalysisPromptBuilder atsPromptBuilder;

    public ResumeOptimizationServiceImpl(ResumeRepository resumeRepository,
                                         ResumeTemplateRepository templateRepository,
                                         CurrentUserProvider currentUserProvider,
                                         LlmClient llmClient,
                                         ResumeGenerationPlanner generationPlanner,
                                         ResumeContentMerger contentMerger,
                                         ResumeContentValidator contentValidator,
                                         ObjectMapper objectMapper,
                                         ImproveSummaryPromptBuilder summaryPromptBuilder,
                                         ImproveProjectPromptBuilder projectPromptBuilder,
                                         ImproveExperiencePromptBuilder experiencePromptBuilder,
                                         OptimizeResumePromptBuilder optimizePromptBuilder,
                                         AtsAnalysisPromptBuilder atsPromptBuilder) {
        this.resumeRepository = resumeRepository;
        this.templateRepository = templateRepository;
        this.currentUserProvider = currentUserProvider;
        this.llmClient = llmClient;
        this.generationPlanner = generationPlanner;
        this.contentMerger = contentMerger;
        this.contentValidator = contentValidator;
        this.objectMapper = objectMapper;
        this.summaryPromptBuilder = summaryPromptBuilder;
        this.projectPromptBuilder = projectPromptBuilder;
        this.experiencePromptBuilder = experiencePromptBuilder;
        this.optimizePromptBuilder = optimizePromptBuilder;
        this.atsPromptBuilder = atsPromptBuilder;
    }

    @Override
    @Transactional
    public ResumeResponse optimizeSummary(UUID resumeId, String jobDescription) {
        log.info("Optimization Started: summary optimization for resumeId={}", resumeId);
        UUID userId = currentUserProvider.getCurrentUserId();
        Resume resume = getAndVerifyOwnership(resumeId, userId);

        ResumeContent currentContent = getResumeContent(resume);

        // 1. Build prompt
        Prompt prompt = summaryPromptBuilder.build(currentContent.getSummary(), jobDescription);
        log.info("Prompt Generated");

        // 2. Call LLM
        log.info("Groq Request");
        ResumeContent optimizedSummaryWrapper = llmClient.improveSummary(prompt);

        // 3. Merge
        ResumeContent mergedContent = contentMerger.mergeSummary(currentContent, optimizedSummaryWrapper);

        // 4. Validate
        ResumeGenerationPlan plan = getGenerationPlan(resume);
        contentValidator.validate(mergedContent, plan);
        log.info("Validation Passed");

        // 5. Persist
        saveResumeContent(resume, mergedContent);
        log.info("Resume Updated");

        return ResumeMapper.toResponse(resume);
    }

    @Override
    @Transactional
    public ResumeResponse optimizeProject(UUID resumeId, int projectIndex, String jobDescription) {
        log.info("Optimization Started: project index {} optimization for resumeId={}", projectIndex, resumeId);
        UUID userId = currentUserProvider.getCurrentUserId();
        Resume resume = getAndVerifyOwnership(resumeId, userId);

        ResumeContent currentContent = getResumeContent(resume);

        // Verify index is valid before sending request
        if (currentContent.getProjects() == null || projectIndex < 0 || projectIndex >= currentContent.getProjects().size()) {
            throw new IllegalArgumentException("Invalid project index: " + projectIndex);
        }

        ResumeProject targetProject = currentContent.getProjects().get(projectIndex);

        // 1. Build prompt
        Prompt prompt = projectPromptBuilder.build(targetProject, jobDescription);
        log.info("Prompt Generated");

        // 2. Call LLM
        log.info("Groq Request");
        ResumeProject optimizedProject = llmClient.improveProject(prompt);

        // 3. Merge
        ResumeContent mergedContent = contentMerger.mergeProject(currentContent, optimizedProject, projectIndex);

        // 4. Validate
        ResumeGenerationPlan plan = getGenerationPlan(resume);
        contentValidator.validate(mergedContent, plan);
        log.info("Validation Passed");

        // 5. Persist
        saveResumeContent(resume, mergedContent);
        log.info("Resume Updated");

        return ResumeMapper.toResponse(resume);
    }

    @Override
    @Transactional
    public ResumeResponse optimizeExperience(UUID resumeId, int experienceIndex, String jobDescription) {
        log.info("Optimization Started: experience index {} optimization for resumeId={}", experienceIndex, resumeId);
        UUID userId = currentUserProvider.getCurrentUserId();
        Resume resume = getAndVerifyOwnership(resumeId, userId);

        ResumeContent currentContent = getResumeContent(resume);

        // Verify index is valid before sending request
        if (currentContent.getExperience() == null || experienceIndex < 0 || experienceIndex >= currentContent.getExperience().size()) {
            throw new IllegalArgumentException("Invalid experience index: " + experienceIndex);
        }

        ResumeExperience targetExperience = currentContent.getExperience().get(experienceIndex);

        // 1. Build prompt
        Prompt prompt = experiencePromptBuilder.build(targetExperience, jobDescription);
        log.info("Prompt Generated");

        // 2. Call LLM
        log.info("Groq Request");
        ResumeExperience optimizedExperience = llmClient.improveExperience(prompt);

        // 3. Merge
        ResumeContent mergedContent = contentMerger.mergeExperience(currentContent, optimizedExperience, experienceIndex);

        // 4. Validate
        ResumeGenerationPlan plan = getGenerationPlan(resume);
        contentValidator.validate(mergedContent, plan);
        log.info("Validation Passed");

        // 5. Persist
        saveResumeContent(resume, mergedContent);
        log.info("Resume Updated");

        return ResumeMapper.toResponse(resume);
    }

    @Override
    @Transactional
    public ResumeResponse optimizeEntireResume(UUID resumeId, String jobDescription) {
        log.info("Optimization Started: full resume optimization for resumeId={}", resumeId);
        UUID userId = currentUserProvider.getCurrentUserId();
        Resume resume = getAndVerifyOwnership(resumeId, userId);

        ResumeContent currentContent = getResumeContent(resume);

        // 1. Build prompt
        Prompt prompt = optimizePromptBuilder.build(currentContent, jobDescription);
        log.info("Prompt Generated");

        // 2. Call LLM
        log.info("Groq Request");
        ResumeContent optimizedContent = llmClient.optimizeResume(prompt);

        // 3. Validate (entire content replaced here)
        ResumeGenerationPlan plan = getGenerationPlan(resume);
        contentValidator.validate(optimizedContent, plan);
        log.info("Validation Passed");

        // 4. Persist
        saveResumeContent(resume, optimizedContent);
        log.info("Resume Updated");

        return ResumeMapper.toResponse(resume);
    }

    @Override
    @Transactional(readOnly = true)
    public AtsAnalysis analyzeResume(UUID resumeId, String jobDescription) {
        log.info("ATS Analysis Started: resumeId={}", resumeId);
        UUID userId = currentUserProvider.getCurrentUserId();
        Resume resume = getAndVerifyOwnership(resumeId, userId);

        ResumeContent currentContent = getResumeContent(resume);

        // 1. Build prompt
        Prompt prompt = atsPromptBuilder.build(currentContent, jobDescription);
        log.info("Prompt Generated");

        // 2. Call LLM
        log.info("Groq Request");
        AtsAnalysis analysis = llmClient.analyzeResume(prompt);

        log.info("ATS Analysis Completed: score={}", analysis.getScore());
        return analysis;
    }

    private Resume getAndVerifyOwnership(UUID resumeId, UUID userId) {
        return resumeRepository.findById(resumeId)
                .map(r -> {
                    if (!r.getUserId().equals(userId)) {
                        throw new UnauthorizedAccessException(AppConstants.UNAUTHORIZED_ACCESS);
                    }
                    return r;
                })
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.RESUME_NOT_FOUND));
    }

    private ResumeContent getResumeContent(Resume resume) {
        if (resume.getResumeContent() == null || resume.getResumeContent().isNull() || resume.getResumeContent().isEmpty()) {
            return new ResumeContent();
        }
        try {
            return objectMapper.treeToValue(resume.getResumeContent(), ResumeContent.class);
        } catch (Exception e) {
            log.error("Failed to parse resume JSONB tree to ResumeContent", e);
            throw new IllegalArgumentException("Invalid resume content stored in database", e);
        }
    }

    private void saveResumeContent(Resume resume, ResumeContent content) {
        JsonNode node = objectMapper.valueToTree(content);
        resume.setResumeContent(node);
        resumeRepository.save(resume);
    }

    private ResumeGenerationPlan getGenerationPlan(Resume resume) {
        ResumeTemplate template = templateRepository.findById(resume.getTemplateId())
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.TEMPLATE_NOT_FOUND));
        return generationPlanner.plan(template.getSchemaJson());
    }
}
