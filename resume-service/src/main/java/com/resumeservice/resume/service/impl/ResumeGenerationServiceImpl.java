package com.resumeservice.resume.service.impl;

import com.resumeservice.resume.constant.AppConstants;
import com.resumeservice.resume.entity.Resume;
import com.resumeservice.resume.entity.ResumeStatus;
import com.resumeservice.resume.exception.GenerationAlreadyRunningException;
import com.resumeservice.resume.exception.ResourceNotFoundException;
import com.resumeservice.resume.exception.UnauthorizedAccessException;
import com.resumeservice.resume.job.ResumeGenerationJob;
import com.resumeservice.resume.repository.ResumeRepository;
import com.resumeservice.resume.security.CurrentUserProvider;
import com.resumeservice.resume.service.ResumeGenerationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.UUID;

/**
 * Implementation of ResumeGenerationService.
 * Handles validation rules and initiates background async generation execution.
 */
@Service
public class ResumeGenerationServiceImpl implements ResumeGenerationService {

    private static final Logger log = LoggerFactory.getLogger(ResumeGenerationServiceImpl.class);

    private final ResumeRepository resumeRepository;
    private final ResumeGenerationJob generationJob;
    private final CurrentUserProvider currentUserProvider;

    public ResumeGenerationServiceImpl(ResumeRepository resumeRepository,
                                       ResumeGenerationJob generationJob,
                                       CurrentUserProvider currentUserProvider) {
        this.resumeRepository = resumeRepository;
        this.generationJob = generationJob;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional
    public void startGeneration(UUID resumeId, String jobDescription) {
        UUID userId = currentUserProvider.getCurrentUserId();

        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> {
                    log.warn("Resume not found for generation: id={}", resumeId);
                    return new ResourceNotFoundException(AppConstants.RESUME_NOT_FOUND);
                });

        // Verify ownership
        if (!resume.getUserId().equals(userId)) {
            log.warn("Unauthorized attempt to generate resume: id={}, userId={}", resumeId, userId);
            throw new UnauthorizedAccessException(AppConstants.UNAUTHORIZED_ACCESS);
        }

        // Validate resume status constraints
        if (resume.getStatus() == ResumeStatus.GENERATING) {
            log.warn("Generation already running for resumeId: {}", resumeId);
            throw new GenerationAlreadyRunningException("Resume generation is already running");
        }

        if (resume.getStatus() == ResumeStatus.ARCHIVED) {
            log.warn("Attempted generation on archived resumeId: {}", resumeId);
            throw new IllegalArgumentException("Cannot generate content for an archived resume");
        }

        // Allowed when Status is DRAFT, FAILED, or COMPLETED (re-generation)
        if (resume.getStatus() != ResumeStatus.DRAFT
                && resume.getStatus() != ResumeStatus.FAILED
                && resume.getStatus() != ResumeStatus.COMPLETED) {
            log.warn("Generation rejected for status: resumeId={}, status={}", resumeId, resume.getStatus());
            throw new IllegalArgumentException("Generation is allowed only when status is DRAFT, FAILED, or COMPLETED");
        }

        log.info("Resume Generation Requested: resumeId={}, userId={}", resumeId, userId);

        // Update status to GENERATING and flush to DB within this transaction
        resume.setStatus(ResumeStatus.GENERATING);
        resumeRepository.saveAndFlush(resume);

        // Capture values needed by the async job before transaction closes
        String token = currentUserProvider.getCurrentUserToken();

        // Register afterCommit callback so the async job only starts
        // AFTER the GENERATING status is committed and visible in the DB.
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                log.info("Transaction committed. Dispatching async generation for resumeId={}", resumeId);
                generationJob.executeGeneration(resumeId, userId, token, jobDescription);
            }
        });
    }
}
