package com.resumeservice.resume.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeservice.resume.constant.AppConstants;
import com.resumeservice.resume.dto.request.CreateResumeRequest;
import com.resumeservice.resume.dto.request.UpdateResumeRequest;
import com.resumeservice.resume.dto.response.ResumeResponse;
import com.resumeservice.resume.entity.Resume;
import com.resumeservice.resume.entity.ResumeStatus;
import com.resumeservice.resume.entity.ResumeTemplate;
import com.resumeservice.resume.exception.ResourceNotFoundException;
import com.resumeservice.resume.exception.UnauthorizedAccessException;
import com.resumeservice.resume.mapper.ResumeMapper;
import com.resumeservice.resume.repository.ResumeRepository;
import com.resumeservice.resume.repository.ResumeTemplateRepository;
import com.resumeservice.resume.security.CurrentUserProvider;
import com.resumeservice.resume.service.ResumeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of ResumeService.
 * All operations are scoped to the current authenticated user.
 */
@Service
public class ResumeServiceImpl implements ResumeService {

    private static final Logger log = LoggerFactory.getLogger(ResumeServiceImpl.class);

    private final ResumeRepository resumeRepository;
    private final ResumeTemplateRepository templateRepository;
    private final CurrentUserProvider currentUserProvider;
    private final ObjectMapper objectMapper;

    public ResumeServiceImpl(ResumeRepository resumeRepository,
                             ResumeTemplateRepository templateRepository,
                             CurrentUserProvider currentUserProvider,
                             ObjectMapper objectMapper) {
        this.resumeRepository = resumeRepository;
        this.templateRepository = templateRepository;
        this.currentUserProvider = currentUserProvider;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResumeResponse> getAllResumes() {
        UUID userId = currentUserProvider.getCurrentUserId();
        List<Resume> resumes = resumeRepository.findAllByUserIdAndStatusNot(userId, ResumeStatus.ARCHIVED);
        log.debug("Retrieved {} resumes for userId: {}", resumes.size(), userId);
        return resumes.stream()
                .map(ResumeMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ResumeResponse getResumeById(UUID id) {
        UUID userId = currentUserProvider.getCurrentUserId();
        Resume resume = getAndVerifyOwnership(id, userId);
        return ResumeMapper.toResponse(resume);
    }

    @Override
    @Transactional
    public ResumeResponse createResume(CreateResumeRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();

        // Verify template exists and is active
        ResumeTemplate template = templateRepository.findById(request.getTemplateId())
                .orElseThrow(() -> {
                    log.warn("Template not found: {}", request.getTemplateId());
                    return new ResourceNotFoundException(AppConstants.TEMPLATE_NOT_FOUND);
                });

        if (!Boolean.TRUE.equals(template.getActive())) {
            log.warn("Attempted to use inactive template: {}", request.getTemplateId());
            throw new IllegalArgumentException(AppConstants.TEMPLATE_INACTIVE);
        }

        Resume resume = Resume.builder()
                .userId(userId)
                .title(request.getTitle())
                .templateId(request.getTemplateId())
                .status(ResumeStatus.DRAFT)
                .resumeContent(objectMapper.createObjectNode()) // Initialize with empty JSON object {}
                .build();

        // Attach template reference for mapper
        resume.setTemplate(template);

        Resume saved = resumeRepository.save(resume);
        log.info("Resume Created: id={}, title={}, userId={}", saved.getId(), saved.getTitle(), userId);
        return ResumeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ResumeResponse updateResumeTitle(UUID id, UpdateResumeRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();
        Resume resume = getAndVerifyOwnership(id, userId);

        resume.setTitle(request.getTitle());
        if (request.getResumeContent() != null) {
            resume.setResumeContent(request.getResumeContent());
        }
        Resume updated = resumeRepository.save(resume);

        log.info("Resume Updated: id={}, title={}, userId={}", id, updated.getTitle(), userId);
        return ResumeMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void archiveResume(UUID id) {
        UUID userId = currentUserProvider.getCurrentUserId();
        Resume resume = getAndVerifyOwnership(id, userId);

        resume.setStatus(ResumeStatus.ARCHIVED);
        resumeRepository.save(resume);

        log.info("Resume Archived: id={}, userId={}", id, userId);
    }

    private Resume getAndVerifyOwnership(UUID id, UUID userId) {
        return resumeRepository.findById(id)
                .map(r -> {
                    if (!r.getUserId().equals(userId)) {
                        log.warn("Unauthorized attempt to access resume: id={}, userId={}", id, userId);
                        throw new UnauthorizedAccessException(AppConstants.UNAUTHORIZED_ACCESS);
                    }
                    return r;
                })
                .orElseThrow(() -> {
                    log.warn("Resume not found: id={}", id);
                    return new ResourceNotFoundException(AppConstants.RESUME_NOT_FOUND);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public com.resumeservice.resume.dto.response.ResumeStatusResponse getResumeStatus(UUID id) {
        UUID userId = currentUserProvider.getCurrentUserId();
        Resume resume = getAndVerifyOwnership(id, userId);

        return com.resumeservice.resume.dto.response.ResumeStatusResponse.builder()
                .resumeId(resume.getId())
                .status(resume.getStatus().name())
                .updatedAt(resume.getUpdatedAt())
                .build();
    }
}
