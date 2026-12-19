package com.profileservice.profile.service;

import com.profileservice.profile.dto.request.UpdateProfileRequest;
import com.profileservice.profile.dto.response.UserProfileResponse;

/**
 * Service interface for user profile operations.
 */
public interface ProfileService {

    /**
     * Retrieves the current authenticated user's profile.
     *
     * @return the user profile response
     */
    UserProfileResponse getMyProfile();

    /**
     * Partially updates the current authenticated user's profile.
     * Only non-null fields in the request will be applied.
     *
     * @param request the update request with optional fields
     * @return the updated user profile response
     */
    UserProfileResponse updateMyProfile(UpdateProfileRequest request);

    /**
     * Creates a new profile for the current authenticated user.
     *
     * @param request the initial profile details
     * @return the created user profile response
     */
    UserProfileResponse createMyProfile(UpdateProfileRequest request);

    /**
     * Exports the aggregated master career profile for the current user.
     *
     * @return the MasterProfileResponse containing profile, education, skills, projects, etc.
     */
    com.profileservice.profile.dto.response.MasterProfileResponse exportMasterProfile();
}
