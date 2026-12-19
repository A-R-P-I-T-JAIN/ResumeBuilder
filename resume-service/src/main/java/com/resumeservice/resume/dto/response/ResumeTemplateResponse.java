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
 * Response DTO representing a resume template including layout configurations.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Resume template details")
public class ResumeTemplateResponse {

    private UUID id;
    private String name;
    private String description;
    private String previewImage;
    private String schemaJson;
    private Boolean active;
    private Boolean published;
    private String draftHtmlTemplate;
    private String draftCssStyles;
    private String draftSchemaJson;
    private String htmlTemplate;
    private String cssStyles;
    private String filesJson;
    private String draftFilesJson;
    private String templateVersion;
    private String thumbnail;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
