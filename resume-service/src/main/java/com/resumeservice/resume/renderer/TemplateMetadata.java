package com.resumeservice.resume.renderer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data model representing the structure of metadata.json for each template.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TemplateMetadata {
    private String id;
    private String name;
    private String description;
    private String version;
    private String author;
    private String previewImage;
    private boolean active;
    private String category;
}
