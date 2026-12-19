package com.profileservice.profile.dto.request;

import com.profileservice.profile.entity.AchievementType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDate;

/**
 * Request DTO for partially updating a career achievement.
 * All fields are optional.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for updating an achievement. All fields are optional.")
public class UpdateAchievementRequest {

    @Size(max = 150, message = "Title must not exceed 150 characters")
    @Schema(description = "Achievement title")
    private String title;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    @Schema(description = "Detailed description")
    private String description;

    @Size(max = 150, message = "Issuer must not exceed 150 characters")
    @Schema(description = "Awarding organization / issuer")
    private String issuer;

    @Schema(description = "Achievement category / type")
    private AchievementType type;

    @Schema(description = "Date achieved")
    private LocalDate achievementDate;

    @URL(message = "Credential URL must be a valid URL")
    @Schema(description = "Credential or proof URL")
    private String credentialUrl;

    @Schema(description = "Whether this record should be pinned first")
    private Boolean isPinned;
}
