package com.resumeservice.resume.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * JPA entity representing a resume template (e.g. Minimalist, Executive, Modern).
 * Holds layouts (HTML), design parameters (CSS), schemas, and version details.
 */
@Entity
@Table(name = "resume_templates")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "preview_image")
    private String previewImage;

    @Column(name = "schema_json", columnDefinition = "TEXT")
    private String schemaJson;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    @Column(name = "published")
    @Builder.Default
    private Boolean published = true;

    @Column(name = "files_json", columnDefinition = "TEXT")
    private String filesJson;

    @Column(name = "draft_files_json", columnDefinition = "TEXT")
    private String draftFilesJson;

    @Column(name = "draft_html_template", columnDefinition = "TEXT")
    private String draftHtmlTemplate;

    @Column(name = "draft_css_styles", columnDefinition = "TEXT")
    private String draftCssStyles;

    @Column(name = "draft_schema_json", columnDefinition = "TEXT")
    private String draftSchemaJson;

    @Column(name = "html_template", columnDefinition = "TEXT")
    private String htmlTemplate;

    @Column(name = "css_styles", columnDefinition = "TEXT")
    private String cssStyles;

    @Column(name = "template_version")
    private String templateVersion;

    @Column(name = "thumbnail")
    private String thumbnail;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Boolean getPublished() {
        return this.published != null ? this.published : false;
    }
}
