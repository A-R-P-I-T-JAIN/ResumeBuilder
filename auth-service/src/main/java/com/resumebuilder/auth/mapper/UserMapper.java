package com.resumebuilder.auth.mapper;

import com.resumebuilder.auth.dto.response.UserResponse;
import com.resumebuilder.auth.entity.User;

/**
 * Mapper utility for converting between User entity and DTOs.
 */
public final class UserMapper {

    private UserMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a User entity to a UserResponse DTO.
     * Password is never included in the response.
     *
     * @param user the user entity
     * @return the user response DTO
     */
    public static UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())
                .provider(user.getProvider())
                .emailVerified(user.getEmailVerified())
                .role(user.getRole() != null ? user.getRole().name() : "USER")
                .createdAt(user.getCreatedAt())
                .build();
    }
}
