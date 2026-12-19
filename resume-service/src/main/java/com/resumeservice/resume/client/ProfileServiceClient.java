package com.resumeservice.resume.client;

import com.resumeservice.resume.dto.client.MasterProfileResponse;

import java.util.UUID;

/**
 * Client interface for interacting with the Profile Service.
 * Exposes the master profile export contracts using single MasterProfileResponse DTO.
 */
public interface ProfileServiceClient {

    /**
     * Exports the aggregated career profile for the current authenticated user.
     *
     * @return the MasterProfileResponse containing all user details, education, skills, projects, etc.
     */
    MasterProfileResponse exportProfile();

    /**
     * Exports the aggregated career profile for a specific user ID.
     *
     * @param userId the UUID of the target user
     * @return the MasterProfileResponse containing all user details, education, skills, projects, etc.
     */
    MasterProfileResponse exportProfile(UUID userId);

    /**
     * Exports the aggregated career profile for a specific user ID with explicit authorization token.
     *
     * @param userId the UUID of the target user
     * @param token the JWT bearer authorization token
     * @return the MasterProfileResponse
     */
    MasterProfileResponse exportProfile(UUID userId, String token);
}
