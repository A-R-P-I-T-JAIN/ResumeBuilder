package com.resumeservice.resume.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request payload for resume optimization or ATS analysis requests.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Payload containing data to optimize/analyze resume")
public class OptimizationRequest {

    @Schema(description = "Target job description text to align the content to")
    private String jobDescription;
}
