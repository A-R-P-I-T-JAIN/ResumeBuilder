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
 * Request DTO for creating a project highlight.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for creating a project highlight")
public class CreateHighlightRequest {

    @NotBlank(message = "Description is required")
    @Schema(description = "Highlight description / bullet point",
            example = "Designed microservice architecture with 5 services handling 10k+ requests/sec")
    private String description;

    @Positive(message = "Display order must be a positive number")
    @Schema(description = "Display order for ordering highlights", example = "1")
    private Integer displayOrder;
}
