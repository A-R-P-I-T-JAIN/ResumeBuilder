package com.resumeservice.resume.renderer;

import org.springframework.stereotype.Component;

/**
 * Factory class returning a ResumeRenderer implementation based on the template ID.
 * Aligns with the design requirement that future templates require no code changes.
 */
@Component
public class RendererFactory {

    private final ResumeRenderer resumeRenderer;

    public RendererFactory(ResumeRenderer resumeRenderer) {
        this.resumeRenderer = resumeRenderer;
    }

    /**
     * Resolves the appropriate ResumeRenderer instance for a given template ID.
     *
     * @param templateId the UUID or identifier of the template
     * @return the ResumeRenderer implementation
     */
    public ResumeRenderer getRenderer(String templateId) {
        // Since there is only one unified rendering pipeline, return the shared renderer.
        // Future templates will use this same pipeline dynamically without code modifications.
        return resumeRenderer;
    }
}
