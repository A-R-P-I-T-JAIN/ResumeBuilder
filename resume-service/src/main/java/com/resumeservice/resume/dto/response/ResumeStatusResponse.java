package com.resumeservice.resume.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO representing the generation status of a resume.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Resume generation status details")
public class ResumeStatusResponse {

    @Schema(description = "Resume UUID")
    private UUID resumeId;

    @Schema(description = "Current status of the resume", example = "GENERATING")
    private String status;

    @Schema(description = "Timestamp of the last update")
    private LocalDateTime updatedAt;
}
