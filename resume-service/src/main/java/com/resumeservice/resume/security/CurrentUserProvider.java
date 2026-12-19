package com.resumeservice.resume.security;

import com.resumeservice.resume.constant.AppConstants;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Reusable component for accessing the currently authenticated user's details.
 * All controllers and services must use this instead of accessing SecurityContextHolder directly.
 */
@Component
public class CurrentUserProvider {

    /**
     * Returns the current authenticated user's ID extracted from the JWT userId claim.
     *
     * @return the user's UUID
     * @throws IllegalStateException if the user is not authenticated
     */
    public UUID getCurrentUserId() {
        Jwt jwt = getJwt();
        String userId = jwt.getClaimAsString(AppConstants.JWT_CLAIM_USER_ID);
        return UUID.fromString(userId);
    }

    /**
     * Returns the current authenticated user's email extracted from the JWT email claim.
     *
     * @return the user's email address
     * @throws IllegalStateException if the user is not authenticated
     */
    public String getCurrentUserEmail() {
        Jwt jwt = getJwt();
        return jwt.getClaimAsString(AppConstants.JWT_CLAIM_EMAIL);
    }

    /**
     * Returns the current authenticated user's role extracted from the JWT role claim.
     *
     * @return the user's role name string
     * @throws IllegalStateException if the user is not authenticated
     */
    public String getCurrentUserRole() {
        Jwt jwt = getJwt();
        return jwt.getClaimAsString(AppConstants.JWT_CLAIM_ROLE);
    }

    /**
     * Returns the current Authentication object, if present.
     *
     * @return an Optional containing the Authentication, or empty if not authenticated
     */
    public Optional<Authentication> getAuthentication() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication());
    }

    public String getCurrentUserToken() {
        Jwt jwt = getJwt();
        return jwt.getTokenValue();
    }

    private Jwt getJwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new IllegalStateException("No authenticated user found in security context");
        }
        return jwt;
    }
}
