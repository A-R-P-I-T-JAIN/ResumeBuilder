package com.profileservice.profile.service;

import com.profileservice.profile.dto.request.CreateCertificationRequest;
import com.profileservice.profile.dto.request.UpdateCertificationRequest;
import com.profileservice.profile.dto.response.CertificationResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for certification operations.
 */
public interface CertificationService {

    /**
     * Returns all certifications of the authenticated user.
     * Ordered by pinned first, then issueDate descending.
     *
     * @return list of certification responses
     */
    List<CertificationResponse> getAllCertifications();

    /**
     * Returns certification details by ID.
     *
     * @param id the certification ID
     * @return the certification response
     */
    CertificationResponse getCertificationById(UUID id);

    /**
     * Creates a new certification.
     *
     * @param request the create request
     * @return the created certification response
     */
    CertificationResponse createCertification(CreateCertificationRequest request);

    /**
     * Partially updates a certification.
     *
     * @param id      the certification ID
     * @param request the partial update request
     * @return the updated certification response
     */
    CertificationResponse updateCertification(UUID id, UpdateCertificationRequest request);

    /**
     * Deletes a certification.
     *
     * @param id the certification ID
     */
    void deleteCertification(UUID id);
}
