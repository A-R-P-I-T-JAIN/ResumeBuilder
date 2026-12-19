package com.profileservice.profile.client;

import java.util.UUID;

/**
 * Client interface for communicating with the Auth Service.
 * Designed to be implemented using OpenFeign in the future.
 *
 * <p>No implementation is provided at this stage.
 * When OpenFeign is integrated, annotate the implementation with
 * {@code @FeignClient(name = "auth-service", url = "${auth-service.base-url}")}
 */
public interface AuthServiceClient {

    /**
     * Validates an access token with the Auth Service.
     *
     * @param token the JWT access token to validate
     * @return true if the token is valid
     */
    boolean validateToken(String token);

    /**
     * Retrieves user details from the Auth Service by user ID.
     *
     * @param userId the ID of the user
     * @return user details (type will be refined when implemented)
     */
    Object getUserDetails(UUID userId);
}
