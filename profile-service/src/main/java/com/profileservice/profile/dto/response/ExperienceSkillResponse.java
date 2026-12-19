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
 * Response DTO representing a work experience skill mapping.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Experience skill mapping")
public class ExperienceSkillResponse {

    private UUID id;
    private UUID experienceId;
    private UUID skillId;
    private String skillName;
    private String categoryName;
    private LocalDateTime createdAt;
}
