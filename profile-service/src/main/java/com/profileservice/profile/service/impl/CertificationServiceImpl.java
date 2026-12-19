package com.profileservice.profile.service.impl;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.CreateCertificationRequest;
import com.profileservice.profile.dto.request.UpdateCertificationRequest;
import com.profileservice.profile.dto.response.CertificationResponse;
import com.profileservice.profile.entity.Certification;
import com.profileservice.profile.exception.ResourceNotFoundException;
import com.profileservice.profile.mapper.CareerMapper;
import com.profileservice.profile.repository.CertificationRepository;
import com.profileservice.profile.security.CurrentUserProvider;
import com.profileservice.profile.service.CertificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Implementation of CertificationService.
 * All operations are scoped to the current authenticated user.
 */
@Service
public class CertificationServiceImpl implements CertificationService {

    private static final Logger log = LoggerFactory.getLogger(CertificationServiceImpl.class);

    private final CertificationRepository certificationRepository;
    private final CurrentUserProvider currentUserProvider;

    public CertificationServiceImpl(CertificationRepository certificationRepository,
                                    CurrentUserProvider currentUserProvider) {
        this.certificationRepository = certificationRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CertificationResponse> getAllCertifications() {
        UUID userId = currentUserProvider.getCurrentUserId();

        List<Certification> certifications = certificationRepository
                .findAllByUserIdOrderByIsPinnedDescIssueDateDesc(userId);

        log.debug("Retrieved {} certifications for userId: {}", certifications.size(), userId);

        return certifications.stream()
                .map(CareerMapper::toCertificationResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CertificationResponse getCertificationById(UUID id) {
        UUID userId = currentUserProvider.getCurrentUserId();

        Certification certification = certificationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> {
                    log.warn("Certification not found: id={}, userId={}", id, userId);
                    return new ResourceNotFoundException(AppConstants.CERTIFICATION_NOT_FOUND);
                });

        return CareerMapper.toCertificationResponse(certification);
    }

    @Override
    @Transactional
    public CertificationResponse createCertification(CreateCertificationRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();

        // Validate business rules
        validateCertificationRules(request.getDoesExpire(), request.getIssueDate(), request.getExpiryDate());

        Certification certification = CareerMapper.toCertificationEntity(request, userId);
        Certification saved = certificationRepository.save(certification);

        log.info("Certification created: userId={}, certificationId={}, name={}",
                userId, saved.getId(), saved.getName());

        return CareerMapper.toCertificationResponse(saved);
    }

    @Override
    @Transactional
    public CertificationResponse updateCertification(UUID id, UpdateCertificationRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();

        Certification certification = certificationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> {
                    log.warn("Certification not found for update: id={}, userId={}", id, userId);
                    return new ResourceNotFoundException(AppConstants.CERTIFICATION_NOT_FOUND);
                });

        applyPartialUpdate(certification, request);

        // Validate business rules after updates are merged
        validateCertificationRules(certification.getDoesExpire(), certification.getIssueDate(), certification.getExpiryDate());

        Certification updated = certificationRepository.save(certification);
        log.info("Certification updated: userId={}, certificationId={}", userId, id);

        return CareerMapper.toCertificationResponse(updated);
    }

    @Override
    @Transactional
    public void deleteCertification(UUID id) {
        UUID userId = currentUserProvider.getCurrentUserId();

        Certification certification = certificationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> {
                    log.warn("Certification not found for deletion: id={}, userId={}", id, userId);
                    return new ResourceNotFoundException(AppConstants.CERTIFICATION_NOT_FOUND);
                });

        certificationRepository.delete(certification);
        log.info("Certification deleted: userId={}, certificationId={}", userId, id);
    }

    /**
     * Validates expiration constraints and issue/expiry dates.
     */
    private void validateCertificationRules(Boolean doesExpire, LocalDate issueDate, LocalDate expiryDate) {
        boolean expires = doesExpire != null && doesExpire;

        if (expires) {
            if (expiryDate == null) {
                throw new IllegalArgumentException(AppConstants.EXPIRY_DATE_REQUIRED);
            }
        } else {
            if (expiryDate != null) {
                throw new IllegalArgumentException(AppConstants.EXPIRY_DATE_MUST_BE_NULL);
            }
        }

        if (issueDate != null && expiryDate != null && issueDate.isAfter(expiryDate)) {
            throw new IllegalArgumentException(AppConstants.ISSUE_DATE_AFTER_EXPIRY);
        }
    }

    /**
     * Applies only non-null fields from the request to the entity.
     */
    private void applyPartialUpdate(Certification certification, UpdateCertificationRequest request) {
        if (request.getName() != null) {
            certification.setName(request.getName());
        }
        if (request.getIssuer() != null) {
            certification.setIssuer(request.getIssuer());
        }
        if (request.getCredentialId() != null) {
            certification.setCredentialId(request.getCredentialId());
        }
        if (request.getCredentialUrl() != null) {
            certification.setCredentialUrl(request.getCredentialUrl());
        }
        if (request.getVerificationUrl() != null) {
            certification.setVerificationUrl(request.getVerificationUrl());
        }
        if (request.getDoesExpire() != null) {
            certification.setDoesExpire(request.getDoesExpire());
        }
        if (request.getIssueDate() != null) {
            certification.setIssueDate(request.getIssueDate());
        }
        if (request.getExpiryDate() != null) {
            certification.setExpiryDate(request.getExpiryDate());
        }
        if (request.getIsPinned() != null) {
            certification.setIsPinned(request.getIsPinned());
        }
    }
}
