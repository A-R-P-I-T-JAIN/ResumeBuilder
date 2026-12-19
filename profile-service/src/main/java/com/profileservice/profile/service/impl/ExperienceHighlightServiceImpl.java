package com.profileservice.profile.service.impl;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.CreateExperienceHighlightRequest;
import com.profileservice.profile.dto.request.UpdateExperienceHighlightRequest;
import com.profileservice.profile.dto.response.ExperienceHighlightResponse;
import com.profileservice.profile.entity.ExperienceHighlight;
import com.profileservice.profile.exception.ResourceNotFoundException;
import com.profileservice.profile.mapper.ExperienceMapper;
import com.profileservice.profile.repository.ExperienceHighlightRepository;
import com.profileservice.profile.repository.ExperienceRepository;
import com.profileservice.profile.security.CurrentUserProvider;
import com.profileservice.profile.service.ExperienceHighlightService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of ExperienceHighlightService.
 * All operations verify experience ownership through the authenticated user.
 */
@Service
public class ExperienceHighlightServiceImpl implements ExperienceHighlightService {

    private static final Logger log = LoggerFactory.getLogger(ExperienceHighlightServiceImpl.class);

    private final ExperienceHighlightRepository highlightRepository;
    private final ExperienceRepository experienceRepository;
    private final CurrentUserProvider currentUserProvider;

    public ExperienceHighlightServiceImpl(ExperienceHighlightRepository highlightRepository,
                                           ExperienceRepository experienceRepository,
                                           CurrentUserProvider currentUserProvider) {
        this.highlightRepository = highlightRepository;
        this.experienceRepository = experienceRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExperienceHighlightResponse> getHighlightsByExperienceId(UUID experienceId) {
        UUID userId = currentUserProvider.getCurrentUserId();
        verifyExperienceOwnership(experienceId, userId);

        List<ExperienceHighlight> highlights = highlightRepository
                .findAllByExperienceIdOrderByDisplayOrderAsc(experienceId);

        log.debug("Retrieved {} highlights for experienceId: {}", highlights.size(), experienceId);

        return highlights.stream()
                .map(ExperienceMapper::toHighlightResponse)
                .toList();
    }

    @Override
    @Transactional
    public ExperienceHighlightResponse createHighlight(UUID experienceId, CreateExperienceHighlightRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();
        verifyExperienceOwnership(experienceId, userId);

        ExperienceHighlight highlight = ExperienceHighlight.builder()
                .experienceId(experienceId)
                .description(request.getDescription())
                .displayOrder(request.getDisplayOrder())
                .build();

        ExperienceHighlight saved = highlightRepository.save(highlight);

        log.info("Highlight added to experience: experienceId={}, highlightId={}", experienceId, saved.getId());
        return ExperienceMapper.toHighlightResponse(saved);
    }

    @Override
    @Transactional
    public ExperienceHighlightResponse updateHighlight(UUID highlightId, UpdateExperienceHighlightRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();

        ExperienceHighlight highlight = highlightRepository.findById(highlightId)
                .orElseThrow(() -> {
                    log.warn("Highlight not found: {}", highlightId);
                    return new ResourceNotFoundException(AppConstants.EXPERIENCE_HIGHLIGHT_NOT_FOUND);
                });

        // Verify ownership through the experience record
        verifyExperienceOwnership(highlight.getExperienceId(), userId);

        if (request.getDescription() != null) {
            highlight.setDescription(request.getDescription());
        }
        if (request.getDisplayOrder() != null) {
            highlight.setDisplayOrder(request.getDisplayOrder());
        }

        ExperienceHighlight updated = highlightRepository.save(highlight);

        log.info("Highlight updated: highlightId={}", highlightId);
        return ExperienceMapper.toHighlightResponse(updated);
    }

    @Override
    @Transactional
    public void deleteHighlight(UUID highlightId) {
        UUID userId = currentUserProvider.getCurrentUserId();

        ExperienceHighlight highlight = highlightRepository.findById(highlightId)
                .orElseThrow(() -> {
                    log.warn("Highlight not found for deletion: {}", highlightId);
                    return new ResourceNotFoundException(AppConstants.EXPERIENCE_HIGHLIGHT_NOT_FOUND);
                });

        // Verify ownership through the experience record
        verifyExperienceOwnership(highlight.getExperienceId(), userId);

        highlightRepository.delete(highlight);
        log.info("Highlight deleted from experience: highlightId={}", highlightId);
    }

    /**
     * Verifies that the experience record belongs to the specified user.
     */
    private void verifyExperienceOwnership(UUID experienceId, UUID userId) {
        if (!experienceRepository.existsByIdAndUserId(experienceId, userId)) {
            log.warn("Experience ownership check failed: experienceId={}, userId={}", experienceId, userId);
            throw new ResourceNotFoundException(AppConstants.EXPERIENCE_NOT_FOUND);
        }
    }
}
