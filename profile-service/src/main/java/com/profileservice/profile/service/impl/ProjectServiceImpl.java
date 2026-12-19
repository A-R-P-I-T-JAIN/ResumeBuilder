package com.profileservice.profile.service.impl;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.CreateProjectRequest;
import com.profileservice.profile.dto.request.UpdateProjectRequest;
import com.profileservice.profile.dto.response.ProjectHighlightResponse;
import com.profileservice.profile.dto.response.ProjectResponse;
import com.profileservice.profile.dto.response.ProjectSkillResponse;
import com.profileservice.profile.entity.Project;
import com.profileservice.profile.exception.ResourceNotFoundException;
import com.profileservice.profile.mapper.ProjectMapper;
import com.profileservice.profile.repository.ProjectHighlightRepository;
import com.profileservice.profile.repository.ProjectRepository;
import com.profileservice.profile.repository.ProjectSkillRepository;
import com.profileservice.profile.security.CurrentUserProvider;
import com.profileservice.profile.service.ProjectService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of ProjectService.
 * All operations are scoped to the current authenticated user.
 */
@Service
public class ProjectServiceImpl implements ProjectService {

    private static final Logger log = LoggerFactory.getLogger(ProjectServiceImpl.class);

    private final ProjectRepository projectRepository;
    private final ProjectHighlightRepository highlightRepository;
    private final ProjectSkillRepository projectSkillRepository;
    private final CurrentUserProvider currentUserProvider;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              ProjectHighlightRepository highlightRepository,
                              ProjectSkillRepository projectSkillRepository,
                              CurrentUserProvider currentUserProvider) {
        this.projectRepository = projectRepository;
        this.highlightRepository = highlightRepository;
        this.projectSkillRepository = projectSkillRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        UUID userId = currentUserProvider.getCurrentUserId();

        List<Project> projects = projectRepository
                .findAllByUserIdOrderByIsPinnedDescUpdatedAtDesc(userId);

        log.debug("Retrieved {} projects for userId: {}", projects.size(), userId);

        return projects.stream()
                .map(ProjectMapper::toProjectResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(UUID id) {
        UUID userId = currentUserProvider.getCurrentUserId();

        Project project = projectRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> {
                    log.warn("Project not found: id={}, userId={}", id, userId);
                    return new ResourceNotFoundException(AppConstants.PROJECT_NOT_FOUND);
                });

        // Load highlights and skills for the detail view
        List<ProjectHighlightResponse> highlights = highlightRepository
                .findAllByProjectIdOrderByDisplayOrderAsc(id)
                .stream()
                .map(ProjectMapper::toHighlightResponse)
                .toList();

        List<ProjectSkillResponse> skills = projectSkillRepository
                .findAllByProjectId(id)
                .stream()
                .map(ProjectMapper::toProjectSkillResponse)
                .toList();

        log.debug("Project detail retrieved: id={}, highlights={}, skills={}",
                id, highlights.size(), skills.size());

        return ProjectMapper.toProjectDetailResponse(project, highlights, skills);
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();

        // Validate date range
        validateDateRange(request.getStartDate(), request.getEndDate());

        Project project = ProjectMapper.toProjectEntity(request, userId);
        Project savedProject = projectRepository.save(project);

        log.info("Project created: userId={}, projectId={}, title={}",
                userId, savedProject.getId(), savedProject.getTitle());

        return ProjectMapper.toProjectResponse(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(UUID id, UpdateProjectRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();

        Project project = projectRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> {
                    log.warn("Project not found for update: id={}, userId={}", id, userId);
                    return new ResourceNotFoundException(AppConstants.PROJECT_NOT_FOUND);
                });

        applyPartialUpdate(project, request);

        // Validate date range after applying updates
        validateDateRange(project.getStartDate(), project.getEndDate());

        Project updatedProject = projectRepository.save(project);
        log.info("Project updated: userId={}, projectId={}", userId, id);

        return ProjectMapper.toProjectResponse(updatedProject);
    }

    @Override
    @Transactional
    public void deleteProject(UUID id) {
        UUID userId = currentUserProvider.getCurrentUserId();

        Project project = projectRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> {
                    log.warn("Project not found for deletion: id={}, userId={}", id, userId);
                    return new ResourceNotFoundException(AppConstants.PROJECT_NOT_FOUND);
                });

        // Cascade delete handles highlights and project skills automatically
        projectRepository.delete(project);
        log.info("Project deleted: userId={}, projectId={}", userId, id);
    }

    /**
     * Validates that startDate is not after endDate.
     */
    private void validateDateRange(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(AppConstants.START_DATE_AFTER_END_DATE);
        }
    }

    /**
     * Applies only non-null fields from the request to the entity.
     */
    private void applyPartialUpdate(Project project, UpdateProjectRequest request) {
        if (request.getTitle() != null) {
            project.setTitle(request.getTitle());
        }
        if (request.getOverview() != null) {
            project.setOverview(request.getOverview());
        }
        if (request.getGithubUrl() != null) {
            project.setGithubUrl(request.getGithubUrl());
        }
        if (request.getLiveUrl() != null) {
            project.setLiveUrl(request.getLiveUrl());
        }
        if (request.getProjectType() != null) {
            project.setProjectType(request.getProjectType());
        }
        if (request.getStatus() != null) {
            project.setStatus(request.getStatus());
        }
        if (request.getIsPinned() != null) {
            project.setIsPinned(request.getIsPinned());
        }
        if (request.getStartDate() != null) {
            project.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            project.setEndDate(request.getEndDate());
        }
    }
}
