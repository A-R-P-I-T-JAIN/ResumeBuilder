package com.resumebuilder.auth.dto.response;

import com.resumebuilder.auth.entity.Provider;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for user details.
 * Never includes the password field.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private UUID userId;
    private String name;
    private String email;
    private Provider provider;
    private Boolean emailVerified;
    private String role;
    private LocalDateTime createdAt;
}
