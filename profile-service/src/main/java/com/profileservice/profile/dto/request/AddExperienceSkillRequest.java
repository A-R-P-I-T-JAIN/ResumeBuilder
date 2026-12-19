package com.profileservice.profile.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Request DTO for attaching a master skill to an experience.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for attaching a skill to an experience")
public class AddExperienceSkillRequest {

    @NotNull(message = "Skill ID is required")
    @Schema(description = "UUID of the master skill to attach", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID skillId;
}
