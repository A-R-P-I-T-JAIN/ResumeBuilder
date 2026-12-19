package com.resumeservice.resume.dto.response;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO representing resume details.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Resume details")
public class ResumeResponse {

    private UUID id;
    private UUID userId;
    private String title;
    private UUID templateId;
    private String templateName;
    private String status;
    private JsonNode resumeContent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
