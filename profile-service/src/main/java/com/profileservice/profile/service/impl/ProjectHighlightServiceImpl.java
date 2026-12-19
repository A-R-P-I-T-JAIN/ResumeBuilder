package com.profileservice.profile.service.impl;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.CreateHighlightRequest;
import com.profileservice.profile.dto.request.UpdateHighlightRequest;
import com.profileservice.profile.dto.response.ProjectHighlightResponse;
import com.profileservice.profile.entity.ProjectHighlight;
import com.profileservice.profile.exception.ResourceNotFoundException;
import com.profileservice.profile.mapper.ProjectMapper;
import com.profileservice.profile.repository.ProjectHighlightRepository;
import com.profileservice.profile.repository.ProjectRepository;
import com.profileservice.profile.security.CurrentUserProvider;
import com.profileservice.profile.service.ProjectHighlightService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of ProjectHighlightService.
 * All operations verify project ownership through the authenticated user.
 */
@Service
public class ProjectHighlightServiceImpl implements ProjectHighlightService {

    private static final Logger log = LoggerFactory.getLogger(ProjectHighlightServiceImpl.class);

    private final ProjectHighlightRepository highlightRepository;
    private final ProjectRepository projectRepository;
    private final CurrentUserProvider currentUserProvider;

    public ProjectHighlightServiceImpl(ProjectHighlightRepository highlightRepository,
                                       ProjectRepository projectRepository,
                                       CurrentUserProvider currentUserProvider) {
        this.highlightRepository = highlightRepository;
        this.projectRepository = projectRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectHighlightResponse> getHighlightsByProjectId(UUID projectId) {
        UUID userId = currentUserProvider.getCurrentUserId();
        verifyProjectOwnership(projectId, userId);

        List<ProjectHighlight> highlights = highlightRepository
                .findAllByProjectIdOrderByDisplayOrderAsc(projectId);

        log.debug("Retrieved {} highlights for projectId: {}", highlights.size(), projectId);

        return highlights.stream()
                .map(ProjectMapper::toHighlightResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectHighlightResponse createHighlight(UUID projectId, CreateHighlightRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();
        verifyProjectOwnership(projectId, userId);

        ProjectHighlight highlight = ProjectHighlight.builder()
                .projectId(projectId)
                .description(request.getDescription())
                .displayOrder(request.getDisplayOrder())
                .build();

        ProjectHighlight saved = highlightRepository.save(highlight);

        log.info("Highlight added: projectId={}, highlightId={}", projectId, saved.getId());
        return ProjectMapper.toHighlightResponse(saved);
    }

    @Override
    @Transactional
    public ProjectHighlightResponse updateHighlight(UUID highlightId, UpdateHighlightRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();

        ProjectHighlight highlight = highlightRepository.findById(highlightId)
                .orElseThrow(() -> {
                    log.warn("Highlight not found: {}", highlightId);
                    return new ResourceNotFoundException(AppConstants.HIGHLIGHT_NOT_FOUND);
                });

        // Verify ownership through the project
        verifyProjectOwnership(highlight.getProjectId(), userId);

        if (request.getDescription() != null) {
            highlight.setDescription(request.getDescription());
        }
        if (request.getDisplayOrder() != null) {
            highlight.setDisplayOrder(request.getDisplayOrder());
        }

        ProjectHighlight updated = highlightRepository.save(highlight);

        log.info("Highlight updated: highlightId={}", highlightId);
        return ProjectMapper.toHighlightResponse(updated);
    }

    @Override
    @Transactional
    public void deleteHighlight(UUID highlightId) {
        UUID userId = currentUserProvider.getCurrentUserId();

        ProjectHighlight highlight = highlightRepository.findById(highlightId)
                .orElseThrow(() -> {
                    log.warn("Highlight not found for deletion: {}", highlightId);
                    return new ResourceNotFoundException(AppConstants.HIGHLIGHT_NOT_FOUND);
                });

        // Verify ownership through the project
        verifyProjectOwnership(highlight.getProjectId(), userId);

        highlightRepository.delete(highlight);
        log.info("Highlight deleted: highlightId={}", highlightId);
    }

    /**
     * Verifies that the project belongs to the specified user.
     */
    private void verifyProjectOwnership(UUID projectId, UUID userId) {
        if (!projectRepository.existsByIdAndUserId(projectId, userId)) {
            log.warn("Project ownership check failed: projectId={}, userId={}", projectId, userId);
            throw new ResourceNotFoundException(AppConstants.PROJECT_NOT_FOUND);
        }
    }
}
