package com.profileservice.profile.dto.response;

import com.profileservice.profile.entity.AchievementType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO representing an achievement record.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Achievement details")
public class AchievementResponse {

    private UUID id;
    private UUID userId;
    private String title;
    private String description;
    private String issuer;
    private AchievementType type;
    private LocalDate achievementDate;
    private String credentialUrl;
    private Boolean isPinned;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
