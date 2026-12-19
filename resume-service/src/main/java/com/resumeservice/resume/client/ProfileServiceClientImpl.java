package com.resumeservice.resume.client;

import com.resumeservice.resume.dto.client.MasterProfileResponse;
import com.resumeservice.resume.exception.ProfileServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.UUID;

/**
 * Implementation of ProfileServiceClient that communicates with the Profile Service.
 * Uses Spring WebClient to request exports, handles authorization token forwarding, timeouts, and retries.
 */
@Component
public class ProfileServiceClientImpl implements ProfileServiceClient {

    private static final Logger log = LoggerFactory.getLogger(ProfileServiceClientImpl.class);

    private final WebClient webClient;

    @Value("${profile-service.retry-count:2}")
    private int retryCount;

    public ProfileServiceClientImpl(WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public MasterProfileResponse exportProfile() {
        UUID currentUserId = getCurrentUserIdFromContext();
        return exportProfile(currentUserId);
    }

    @Override
    public MasterProfileResponse exportProfile(UUID userId) {
        return exportProfile(userId, getCurrentTokenValue());
    }

    @Override
    public MasterProfileResponse exportProfile(UUID userId, String token) {
        log.info("Requesting master profile export for userId: {}", userId);

        try {
            // Call GET /api/profile/v1/export
            // WebClient wraps response in our generic ApiResponse wrapper structure if needed, or directly.
            // All endpoints in previous phases returned ApiResponse<T>. So it will return ApiResponse<MasterProfileResponse>.
            
            return webClient.get()
                    .uri("/api/profile/v1/export")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, clientResponse -> 
                            clientResponse.bodyToMono(String.class)
                                    .flatMap(body -> {
                                        log.error("Profile Service returned error: status={}, body={}", 
                                                clientResponse.statusCode(), body);
                                        return Mono.error(new ProfileServiceException(
                                                "Profile Service API error: " + clientResponse.statusCode() + " - " + body));
                                    })
                    )
                    // Parse as ApiResponse wrapper
                    .bodyToMono(new org.springframework.core.ParameterizedTypeReference<com.resumeservice.resume.dto.response.ApiResponse<MasterProfileResponse>>() {})
                    .timeout(Duration.ofSeconds(10))
                    .retryWhen(Retry.backoff(retryCount, Duration.ofMillis(500))
                            .filter(throwable -> !(throwable instanceof ProfileServiceException)) // don't retry 4xx/5xx business exceptions
                            .doBeforeRetry(retrySignal -> log.warn("Retrying Profile Service connection. Retry #{}", retrySignal.totalRetries() + 1))
                    )
                    .map(apiResponse -> {
                        if (apiResponse == null || !apiResponse.isSuccess() || apiResponse.getData() == null) {
                            throw new ProfileServiceException("Profile Service returned unsuccessful response: " 
                                    + (apiResponse != null ? apiResponse.getMessage() : "Empty response"));
                        }
                        return apiResponse.getData();
                    })
                    .block(); // Block to make the interface signature synchronous
        } catch (Exception e) {
            log.error("Failed to export profile from Profile Service for userId: {}", userId, e);
            if (e instanceof ProfileServiceException) {
                throw (ProfileServiceException) e;
            }
            throw new ProfileServiceException("Failed to export career profile: " + e.getMessage(), e);
        }
    }

    private String getCurrentTokenValue() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            return jwt.getTokenValue();
        }
        throw new ProfileServiceException("Missing bearer authentication token in security context");
    }

    private UUID getCurrentUserIdFromContext() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            String userId = jwt.getClaimAsString("userId");
            if (userId != null) {
                return UUID.fromString(userId);
            }
        }
        throw new ProfileServiceException("Missing user identity in security context");
    }
}
