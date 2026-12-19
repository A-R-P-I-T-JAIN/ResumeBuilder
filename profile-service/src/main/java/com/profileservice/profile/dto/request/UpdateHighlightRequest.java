package com.profileservice.profile.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO for partial highlight updates (PATCH).
 * All fields are optional.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for updating a project highlight. All fields are optional.")
public class UpdateHighlightRequest {

    @Schema(description = "Highlight description / bullet point")
    private String description;

    @Positive(message = "Display order must be a positive number")
    @Schema(description = "Display order for ordering highlights", example = "2")
    private Integer displayOrder;
}
