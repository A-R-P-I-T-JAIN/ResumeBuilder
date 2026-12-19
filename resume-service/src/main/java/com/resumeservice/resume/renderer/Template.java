package com.resumeservice.resume.renderer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Domain model representing a loaded and cached resume template.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Template {
    private TemplateMetadata metadata;
    private String htmlTemplate;
    private String cssStyles;
    private String schemaJson;
}
