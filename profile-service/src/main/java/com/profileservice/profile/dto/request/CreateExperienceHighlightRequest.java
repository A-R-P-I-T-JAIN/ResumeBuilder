package com.profileservice.profile.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO for creating a work experience highlight.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for creating an experience highlight")
public class CreateExperienceHighlightRequest {

    @NotBlank(message = "Description is required")
    @Schema(description = "Highlight description / bullet point",
            example = "Decreased service latency by 35% using distributed caching techniques")
    private String description;

    @Positive(message = "Display order must be a positive number")
    @Schema(description = "Display order for ordering highlights", example = "1")
    private Integer displayOrder;
}
