package com.resumeservice.resume.renderer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeservice.resume.client.ProfileServiceClient;
import com.resumeservice.resume.dto.client.MasterProfileResponse;
import com.resumeservice.resume.entity.Resume;
import com.resumeservice.resume.exception.TemplateNotFoundException;
import com.resumeservice.resume.exception.RenderingException;
import com.resumeservice.resume.model.ResumeContent;
import com.resumeservice.resume.security.CurrentUserProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Main coordinator service implementing ResumeRenderer.
 * Loads resume content, fetches template config, and compiles into output HTML.
 */
@Service
public class TemplateRenderer implements ResumeRenderer {

    private static final Logger log = LoggerFactory.getLogger(TemplateRenderer.class);

    private final TemplateLoader templateLoader;
    private final HtmlRenderer htmlRenderer;
    private final ProfileServiceClient profileServiceClient;
    private final CurrentUserProvider currentUserProvider;
    private final ObjectMapper objectMapper;

    public TemplateRenderer(TemplateLoader templateLoader,
                            HtmlRenderer htmlRenderer,
                            ProfileServiceClient profileServiceClient,
                            CurrentUserProvider currentUserProvider,
                            ObjectMapper objectMapper) {
        this.templateLoader = templateLoader;
        this.htmlRenderer = htmlRenderer;
        this.profileServiceClient = profileServiceClient;
        this.currentUserProvider = currentUserProvider;
        this.objectMapper = objectMapper;
    }

    @Override
    public String renderHtml(Resume resume) {
        String templateIdStr = resume.getTemplateId().toString();
        log.info("Rendering Started: resumeId={}, templateId={}", resume.getId(), templateIdStr);

        // 1. Fetch template from filesystem cache
        Template template = templateLoader.getTemplate(templateIdStr)
                .orElseThrow(() -> new TemplateNotFoundException(
                        "Template with ID " + templateIdStr + " not found on filesystem."));

        // 2. Load and deserialize ResumeContent JSONB
        ResumeContent content;
        try {
            if (resume.getResumeContent() == null || resume.getResumeContent().isNull() || resume.getResumeContent().isEmpty()) {
                content = new ResumeContent();
            } else {
                content = objectMapper.treeToValue(resume.getResumeContent(), ResumeContent.class);
            }
        } catch (Exception ex) {
            log.error("Failed deserializing resumeContent node for resumeId: {}", resume.getId(), ex);
            throw new RenderingException("Invalid ResumeContent JSON layout.", ex);
        }

        // 3. Export profile details from Profile Service
        MasterProfileResponse profileData = profileServiceClient.exportProfile(resume.getUserId());
        if (profileData == null || profileData.getProfile() == null) {
            throw new RenderingException("Failed fetching user profile details for rendering.");
        }

        // 4. Retrieve email from security context
        String userEmail = "";
        try {
            userEmail = currentUserProvider.getCurrentUserEmail();
        } catch (Exception ex) {
            log.debug("Email not available in current security context: {}", ex.getMessage());
        }

        // 5. Delegate rendering to HtmlRenderer
        String html = htmlRenderer.render(content, profileData.getProfile(), template, userEmail);

        log.info("Rendering Finished: resumeId={}, templateId={}", resume.getId(), templateIdStr);
        return html;
    }
}
