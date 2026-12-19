package com.profileservice.profile.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO for updating a user skill (only isPinned can be modified).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for updating a user skill")
public class UpdateUserSkillRequest {

    @NotNull(message = "isPinned is required")
    @Schema(description = "Whether this skill should be pinned", example = "true")
    private Boolean isPinned;
}
