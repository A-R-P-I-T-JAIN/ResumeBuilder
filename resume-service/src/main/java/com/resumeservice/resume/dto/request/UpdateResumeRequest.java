package com.resumeservice.resume.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO for updating a resume (only title can be modified).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for updating a resume's title")
public class UpdateResumeRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 120, message = "Title must not exceed 120 characters")
    @Schema(description = "New resume title / label", example = "Senior Software Engineer Resume")
    private String title;

    @Schema(description = "JSON representing resume content sections")
    private com.fasterxml.jackson.databind.JsonNode resumeContent;
}
