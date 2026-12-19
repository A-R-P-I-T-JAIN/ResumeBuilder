package com.resumeservice.resume.mapper;

import com.resumeservice.resume.dto.response.ResumeResponse;
import com.resumeservice.resume.dto.response.ResumeTemplateResponse;
import com.resumeservice.resume.entity.Resume;
import com.resumeservice.resume.entity.ResumeTemplate;

/**
 * Mapper utility for converting between resume entities and DTOs.
 */
public final class ResumeMapper {

    private ResumeMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a Resume entity to a ResumeResponse DTO.
     */
    public static ResumeResponse toResponse(Resume resume) {
        ResumeResponse.ResumeResponseBuilder builder = ResumeResponse.builder()
                .id(resume.getId())
                .userId(resume.getUserId())
                .title(resume.getTitle())
                .templateId(resume.getTemplateId())
                .status(resume.getStatus().name())
                .resumeContent(resume.getResumeContent())
                .createdAt(resume.getCreatedAt())
                .updatedAt(resume.getUpdatedAt());

        if (resume.getTemplate() != null) {
            builder.templateName(resume.getTemplate().getName());
        }

        return builder.build();
    }

    /**
     * Converts a ResumeTemplate entity to a ResumeTemplateResponse DTO.
     */
    public static ResumeTemplateResponse toTemplateResponse(ResumeTemplate template) {
        return ResumeTemplateResponse.builder()
                .id(template.getId())
                .name(template.getName())
                .description(template.getDescription())
                .previewImage(template.getPreviewImage())
                .schemaJson(template.getSchemaJson())
                .active(template.getActive())
                .published(template.getPublished())
                .draftHtmlTemplate(template.getDraftHtmlTemplate())
                .draftCssStyles(template.getDraftCssStyles())
                .draftSchemaJson(template.getDraftSchemaJson())
                .htmlTemplate(template.getHtmlTemplate())
                .cssStyles(template.getCssStyles())
                .filesJson(template.getFilesJson())
                .draftFilesJson(template.getDraftFilesJson())
                .templateVersion(template.getTemplateVersion())
                .thumbnail(template.getThumbnail())
                .createdAt(template.getCreatedAt())
                .updatedAt(template.getUpdatedAt())
                .build();
    }
}
