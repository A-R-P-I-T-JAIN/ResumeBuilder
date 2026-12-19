package com.profileservice.profile.dto.request;

import com.profileservice.profile.entity.AchievementType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDate;

/**
 * Request DTO for creating a career achievement.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for creating an achievement")
public class CreateAchievementRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 150, message = "Title must not exceed 150 characters")
    @Schema(description = "Achievement title", example = "First Place at Smart India Hackathon")
    private String title;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    @Schema(description = "Detailed description", example = "Developed a real-time tracking tool for logistics.")
    private String description;

    @Size(max = 150, message = "Issuer must not exceed 150 characters")
    @Schema(description = "Awarding organization / issuer", example = "Ministry of Education")
    private String issuer;

    @Schema(description = "Achievement category / type", example = "HACKATHON")
    private AchievementType type;

    @Schema(description = "Date achieved (cannot be in the future)", example = "2023-11-20")
    private LocalDate achievementDate;

    @URL(message = "Credential URL must be a valid URL")
    @Schema(description = "Credential or proof URL", example = "https://example.com/certificate/sih123")
    private String credentialUrl;

    @Schema(description = "Whether this record should be pinned first", example = "false")
    private Boolean isPinned;
}
