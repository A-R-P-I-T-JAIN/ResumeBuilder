package com.profileservice.profile.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for a user's skill mapping.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "User skill mapping details")
public class UserSkillResponse {

    private UUID id;
    private UUID skillId;
    private String skillName;
    private String categoryName;
    private Boolean isPinned;
    private LocalDateTime createdAt;
}
