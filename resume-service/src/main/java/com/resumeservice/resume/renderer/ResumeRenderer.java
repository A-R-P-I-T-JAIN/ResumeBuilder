package com.resumeservice.resume.renderer;

import com.resumeservice.resume.entity.Resume;

/**
 * Interface representing the resume template renderer contract.
 * Exposes a method to render a resume entity to HTML format.
 */
public interface ResumeRenderer {

    /**
     * Renders a resume template.
     *
     * @param resume the resume entity containing sections and template layout info
     * @return the rendered HTML string
     */
    String renderHtml(Resume resume);
}
