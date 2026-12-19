package com.profileservice.profile.service.impl;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.CreateExperienceRequest;
import com.profileservice.profile.dto.request.UpdateExperienceRequest;
import com.profileservice.profile.dto.response.ExperienceHighlightResponse;
import com.profileservice.profile.dto.response.ExperienceResponse;
import com.profileservice.profile.dto.response.ExperienceSkillResponse;
import com.profileservice.profile.entity.Experience;
import com.profileservice.profile.exception.ResourceNotFoundException;
import com.profileservice.profile.mapper.ExperienceMapper;
import com.profileservice.profile.repository.ExperienceHighlightRepository;
import com.profileservice.profile.repository.ExperienceRepository;
import com.profileservice.profile.repository.ExperienceSkillRepository;
import com.profileservice.profile.security.CurrentUserProvider;
import com.profileservice.profile.service.ExperienceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of ExperienceService.
 * All operations are scoped to the current authenticated user.
 */
@Service
public class ExperienceServiceImpl implements ExperienceService {

    private static final Logger log = LoggerFactory.getLogger(ExperienceServiceImpl.class);

    private final ExperienceRepository experienceRepository;
    private final ExperienceHighlightRepository highlightRepository;
    private final ExperienceSkillRepository experienceSkillRepository;
    private final CurrentUserProvider currentUserProvider;

    public ExperienceServiceImpl(ExperienceRepository experienceRepository,
                                 ExperienceHighlightRepository highlightRepository,
                                 ExperienceSkillRepository experienceSkillRepository,
                                 CurrentUserProvider currentUserProvider) {
        this.experienceRepository = experienceRepository;
        this.highlightRepository = highlightRepository;
        this.experienceSkillRepository = experienceSkillRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExperienceResponse> getAllExperiences() {
        UUID userId = currentUserProvider.getCurrentUserId();

        List<Experience> experiences = experienceRepository
                .findAllByUserIdOrderByIsPinnedDescCurrentlyWorkingDescEndDateDesc(userId);

        log.debug("Retrieved {} experiences for userId: {}", experiences.size(), userId);

        return experiences.stream()
                .map(ExperienceMapper::toExperienceResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ExperienceResponse getExperienceById(UUID id) {
        UUID userId = currentUserProvider.getCurrentUserId();

        Experience experience = experienceRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> {
                    log.warn("Experience record not found: id={}, userId={}", id, userId);
                    return new ResourceNotFoundException(AppConstants.EXPERIENCE_NOT_FOUND);
                });

        // Load highlights and skills for the detail view
        List<ExperienceHighlightResponse> highlights = highlightRepository
                .findAllByExperienceIdOrderByDisplayOrderAsc(id)
                .stream()
                .map(ExperienceMapper::toHighlightResponse)
                .toList();

        List<ExperienceSkillResponse> skills = experienceSkillRepository
                .findAllByExperienceId(id)
                .stream()
                .map(ExperienceMapper::toExperienceSkillResponse)
                .toList();

        log.debug("Experience detail retrieved: id={}, highlights={}, skills={}",
                id, highlights.size(), skills.size());

        return ExperienceMapper.toExperienceDetailResponse(experience, highlights, skills);
    }

    @Override
    @Transactional
    public ExperienceResponse createExperience(CreateExperienceRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();

        // Validate business rules
        validateExperienceRules(request.getCurrentlyWorking(), request.getStartDate(), request.getEndDate());

        Experience experience = ExperienceMapper.toExperienceEntity(request, userId);
        Experience saved = experienceRepository.save(experience);

        log.info("Experience created: userId={}, experienceId={}, company={}",
                userId, saved.getId(), saved.getCompany());

        return ExperienceMapper.toExperienceResponse(saved);
    }

    @Override
    @Transactional
    public ExperienceResponse updateExperience(UUID id, UpdateExperienceRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();

        Experience experience = experienceRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> {
                    log.warn("Experience record not found for update: id={}, userId={}", id, userId);
                    return new ResourceNotFoundException(AppConstants.EXPERIENCE_NOT_FOUND);
                });

        applyPartialUpdate(experience, request);

        // Validate rules after partial update is applied
        validateExperienceRules(experience.getCurrentlyWorking(), experience.getStartDate(), experience.getEndDate());

        Experience updated = experienceRepository.save(experience);
        log.info("Experience updated: userId={}, experienceId={}", userId, id);

        return ExperienceMapper.toExperienceResponse(updated);
    }

    @Override
    @Transactional
    public void deleteExperience(UUID id) {
        UUID userId = currentUserProvider.getCurrentUserId();

        Experience experience = experienceRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> {
                    log.warn("Experience record not found for deletion: id={}, userId={}", id, userId);
                    return new ResourceNotFoundException(AppConstants.EXPERIENCE_NOT_FOUND);
                });

        // Cascade delete will delete associated highlights and skills automatically
        experienceRepository.delete(experience);
        log.info("Experience deleted: userId={}, experienceId={}", userId, id);
    }

    /**
     * Validates business rules for currentlyWorking, startDate, and endDate.
     */
    private void validateExperienceRules(Boolean currentlyWorking, java.time.LocalDate startDate, java.time.LocalDate endDate) {
        boolean working = currentlyWorking != null && currentlyWorking;

        if (working) {
            if (endDate != null) {
                throw new IllegalArgumentException(AppConstants.END_DATE_MUST_BE_NULL);
            }
        } else {
            if (endDate == null) {
                throw new IllegalArgumentException(AppConstants.END_DATE_REQUIRED);
            }
        }

        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(AppConstants.START_DATE_AFTER_END_DATE);
        }
    }

    /**
     * Applies only non-null fields from the request to the entity.
     */
    private void applyPartialUpdate(Experience experience, UpdateExperienceRequest request) {
        if (request.getCompany() != null) {
            experience.setCompany(request.getCompany());
        }
        if (request.getRole() != null) {
            experience.setRole(request.getRole());
        }
        if (request.getEmploymentType() != null) {
            experience.setEmploymentType(request.getEmploymentType());
        }
        if (request.getLocation() != null) {
            experience.setLocation(request.getLocation());
        }
        if (request.getCompanyWebsite() != null) {
            experience.setCompanyWebsite(request.getCompanyWebsite());
        }
        if (request.getOverview() != null) {
            experience.setOverview(request.getOverview());
        }
        if (request.getCurrentlyWorking() != null) {
            experience.setCurrentlyWorking(request.getCurrentlyWorking());
        }
        if (request.getIsPinned() != null) {
            experience.setIsPinned(request.getIsPinned());
        }
        if (request.getStartDate() != null) {
            experience.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            experience.setEndDate(request.getEndDate());
        }
    }
}
