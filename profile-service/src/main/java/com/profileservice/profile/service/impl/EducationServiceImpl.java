package com.profileservice.profile.service.impl;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.CreateEducationRequest;
import com.profileservice.profile.dto.request.UpdateEducationRequest;
import com.profileservice.profile.dto.response.EducationResponse;
import com.profileservice.profile.entity.Education;
import com.profileservice.profile.exception.ResourceNotFoundException;
import com.profileservice.profile.mapper.ProfileMapper;
import com.profileservice.profile.repository.EducationRepository;
import com.profileservice.profile.security.CurrentUserProvider;
import com.profileservice.profile.service.EducationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of EducationService.
 * All operations are scoped to the current authenticated user.
 */
@Service
public class EducationServiceImpl implements EducationService {

    private static final Logger log = LoggerFactory.getLogger(EducationServiceImpl.class);

    private final EducationRepository educationRepository;
    private final CurrentUserProvider currentUserProvider;

    public EducationServiceImpl(EducationRepository educationRepository,
                                CurrentUserProvider currentUserProvider) {
        this.educationRepository = educationRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EducationResponse> getAllEducation() {
        UUID userId = currentUserProvider.getCurrentUserId();

        List<Education> educations = educationRepository
                .findAllByUserIdOrderByEndDateDesc(userId);

        log.debug("Retrieved {} education records for userId: {}", educations.size(), userId);

        return educations.stream()
                .map(ProfileMapper::toEducationResponse)
                .toList();
    }

    @Override
    @Transactional
    public EducationResponse createEducation(CreateEducationRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();

        Education education = ProfileMapper.toEducationEntity(request, userId);
        Education savedEducation = educationRepository.save(education);

        log.info("Education record created for userId: {}, educationId: {}",
                userId, savedEducation.getId());

        return ProfileMapper.toEducationResponse(savedEducation);
    }

    @Override
    @Transactional
    public EducationResponse updateEducation(UUID id, UpdateEducationRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();

        Education education = educationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> {
                    log.warn("Education record not found: id={}, userId={}", id, userId);
                    return new ResourceNotFoundException(AppConstants.EDUCATION_NOT_FOUND);
                });

        applyPartialUpdate(education, request);

        Education updatedEducation = educationRepository.save(education);
        log.info("Education record updated: id={}, userId={}", id, userId);

        return ProfileMapper.toEducationResponse(updatedEducation);
    }

    @Override
    @Transactional
    public void deleteEducation(UUID id) {
        UUID userId = currentUserProvider.getCurrentUserId();

        Education education = educationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> {
                    log.warn("Education record not found for deletion: id={}, userId={}", id, userId);
                    return new ResourceNotFoundException(AppConstants.EDUCATION_NOT_FOUND);
                });

        educationRepository.delete(education);
        log.info("Education record deleted: id={}, userId={}", id, userId);
    }

    /**
     * Applies only non-null fields from the request to the entity.
     */
    private void applyPartialUpdate(Education education, UpdateEducationRequest request) {
        if (request.getInstitution() != null) {
            education.setInstitution(request.getInstitution());
        }
        if (request.getDegree() != null) {
            education.setDegree(request.getDegree());
        }
        if (request.getSpecialization() != null) {
            education.setSpecialization(request.getSpecialization());
        }
        if (request.getCgpa() != null) {
            education.setCgpa(request.getCgpa());
        }
        if (request.getStartDate() != null) {
            education.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            education.setEndDate(request.getEndDate());
        }
        if (request.getCurrentlyStudying() != null) {
            education.setCurrentlyStudying(request.getCurrentlyStudying());
        }
    }
}
