package com.profileservice.profile.service.impl;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.AddExperienceSkillRequest;
import com.profileservice.profile.dto.response.ExperienceSkillResponse;
import com.profileservice.profile.entity.ExperienceSkill;
import com.profileservice.profile.entity.Skill;
import com.profileservice.profile.exception.DuplicateResourceException;
import com.profileservice.profile.exception.ResourceNotFoundException;
import com.profileservice.profile.mapper.ExperienceMapper;
import com.profileservice.profile.repository.ExperienceRepository;
import com.profileservice.profile.repository.ExperienceSkillRepository;
import com.profileservice.profile.repository.SkillRepository;
import com.profileservice.profile.security.CurrentUserProvider;
import com.profileservice.profile.service.ExperienceSkillService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of ExperienceSkillService.
 * All operations verify experience record ownership through the authenticated user.
 */
@Service
public class ExperienceSkillServiceImpl implements ExperienceSkillService {

    private static final Logger log = LoggerFactory.getLogger(ExperienceSkillServiceImpl.class);

    private final ExperienceSkillRepository experienceSkillRepository;
    private final ExperienceRepository experienceRepository;
    private final SkillRepository skillRepository;
    private final CurrentUserProvider currentUserProvider;

    public ExperienceSkillServiceImpl(ExperienceSkillRepository experienceSkillRepository,
                                      ExperienceRepository experienceRepository,
                                      SkillRepository skillRepository,
                                      CurrentUserProvider currentUserProvider) {
        this.experienceSkillRepository = experienceSkillRepository;
        this.experienceRepository = experienceRepository;
        this.skillRepository = skillRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExperienceSkillResponse> getSkillsByExperienceId(UUID experienceId) {
        UUID userId = currentUserProvider.getCurrentUserId();
        verifyExperienceOwnership(experienceId, userId);

        List<ExperienceSkill> experienceSkills = experienceSkillRepository.findAllByExperienceId(experienceId);

        log.debug("Retrieved {} skills for experienceId: {}", experienceSkills.size(), experienceId);

        return experienceSkills.stream()
                .map(ExperienceMapper::toExperienceSkillResponse)
                .toList();
    }

    @Override
    @Transactional
    public ExperienceSkillResponse addSkillToExperience(UUID experienceId, AddExperienceSkillRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();
        verifyExperienceOwnership(experienceId, userId);

        // Verify the master skill exists
        Skill skill = skillRepository.findById(request.getSkillId())
                .orElseThrow(() -> {
                    log.warn("Skill not found: {}", request.getSkillId());
                    return new ResourceNotFoundException(AppConstants.SKILL_NOT_FOUND);
                });

        // Check for duplicate
        if (experienceSkillRepository.existsByExperienceIdAndSkillId(experienceId, request.getSkillId())) {
            log.warn("Duplicate experience skill mapping: experienceId={}, skillId={}",
                    experienceId, request.getSkillId());
            throw new DuplicateResourceException(AppConstants.DUPLICATE_EXPERIENCE_SKILL);
        }

        ExperienceSkill experienceSkill = ExperienceSkill.builder()
                .experienceId(experienceId)
                .skillId(request.getSkillId())
                .build();

        ExperienceSkill saved = experienceSkillRepository.save(experienceSkill);

        // Set the skill reference for mapping
        saved.setSkill(skill);

        log.info("Skill attached to experience: experienceId={}, skillName={}", experienceId, skill.getName());
        return ExperienceMapper.toExperienceSkillResponse(saved);
    }

    @Override
    @Transactional
    public void removeSkillFromExperience(UUID experienceId, UUID skillId) {
        UUID userId = currentUserProvider.getCurrentUserId();
        verifyExperienceOwnership(experienceId, userId);

        ExperienceSkill experienceSkill = experienceSkillRepository.findByExperienceIdAndSkillId(experienceId, skillId)
                .orElseThrow(() -> {
                    log.warn("Experience skill not found: experienceId={}, skillId={}", experienceId, skillId);
                    return new ResourceNotFoundException(AppConstants.EXPERIENCE_SKILL_NOT_FOUND);
                });

        experienceSkillRepository.delete(experienceSkill);
        log.info("Skill removed from experience: experienceId={}, skillId={}", experienceId, skillId);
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
