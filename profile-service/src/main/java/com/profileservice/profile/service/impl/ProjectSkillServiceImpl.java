package com.profileservice.profile.service.impl;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.AddProjectSkillRequest;
import com.profileservice.profile.dto.response.ProjectSkillResponse;
import com.profileservice.profile.entity.ProjectSkill;
import com.profileservice.profile.entity.Skill;
import com.profileservice.profile.exception.DuplicateResourceException;
import com.profileservice.profile.exception.ResourceNotFoundException;
import com.profileservice.profile.mapper.ProjectMapper;
import com.profileservice.profile.repository.ProjectRepository;
import com.profileservice.profile.repository.ProjectSkillRepository;
import com.profileservice.profile.repository.SkillRepository;
import com.profileservice.profile.security.CurrentUserProvider;
import com.profileservice.profile.service.ProjectSkillService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of ProjectSkillService.
 * All operations verify project ownership through the authenticated user.
 */
@Service
public class ProjectSkillServiceImpl implements ProjectSkillService {

    private static final Logger log = LoggerFactory.getLogger(ProjectSkillServiceImpl.class);

    private final ProjectSkillRepository projectSkillRepository;
    private final ProjectRepository projectRepository;
    private final SkillRepository skillRepository;
    private final CurrentUserProvider currentUserProvider;

    public ProjectSkillServiceImpl(ProjectSkillRepository projectSkillRepository,
                                   ProjectRepository projectRepository,
                                   SkillRepository skillRepository,
                                   CurrentUserProvider currentUserProvider) {
        this.projectSkillRepository = projectSkillRepository;
        this.projectRepository = projectRepository;
        this.skillRepository = skillRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSkillResponse> getSkillsByProjectId(UUID projectId) {
        UUID userId = currentUserProvider.getCurrentUserId();
        verifyProjectOwnership(projectId, userId);

        List<ProjectSkill> projectSkills = projectSkillRepository.findAllByProjectId(projectId);

        log.debug("Retrieved {} skills for projectId: {}", projectSkills.size(), projectId);

        return projectSkills.stream()
                .map(ProjectMapper::toProjectSkillResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectSkillResponse addSkillToProject(UUID projectId, AddProjectSkillRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();
        verifyProjectOwnership(projectId, userId);

        // Verify the master skill exists
        Skill skill = skillRepository.findById(request.getSkillId())
                .orElseThrow(() -> {
                    log.warn("Skill not found: {}", request.getSkillId());
                    return new ResourceNotFoundException(AppConstants.SKILL_NOT_FOUND);
                });

        // Check for duplicate
        if (projectSkillRepository.existsByProjectIdAndSkillId(projectId, request.getSkillId())) {
            log.warn("Duplicate project skill: projectId={}, skillId={}",
                    projectId, request.getSkillId());
            throw new DuplicateResourceException(AppConstants.DUPLICATE_PROJECT_SKILL);
        }

        ProjectSkill projectSkill = ProjectSkill.builder()
                .projectId(projectId)
                .skillId(request.getSkillId())
                .build();

        ProjectSkill saved = projectSkillRepository.save(projectSkill);

        // Set the skill reference for the mapper
        saved.setSkill(skill);

        log.info("Skill attached to project: projectId={}, skillName={}", projectId, skill.getName());
        return ProjectMapper.toProjectSkillResponse(saved);
    }

    @Override
    @Transactional
    public void removeSkillFromProject(UUID projectId, UUID skillId) {
        UUID userId = currentUserProvider.getCurrentUserId();
        verifyProjectOwnership(projectId, userId);

        ProjectSkill projectSkill = projectSkillRepository.findByProjectIdAndSkillId(projectId, skillId)
                .orElseThrow(() -> {
                    log.warn("Project skill not found: projectId={}, skillId={}", projectId, skillId);
                    return new ResourceNotFoundException(AppConstants.PROJECT_SKILL_NOT_FOUND);
                });

        projectSkillRepository.delete(projectSkill);
        log.info("Skill removed from project: projectId={}, skillId={}", projectId, skillId);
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
