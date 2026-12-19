package com.resumeservice.resume.renderer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Handles loading CSS files from the filesystem for different templates.
 */
@Component
public class CssLoader {

    private static final Logger log = LoggerFactory.getLogger(CssLoader.class);

    /**
     * Loads the CSS content for the given template path.
     *
     * @param templateId the template folder/ID
     * @return the CSS stylesheet content
     */
    public String loadCss(String templateId) {
        log.debug("Loading CSS styles for template: {}", templateId);
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        
        // Try folder lookup
        String path = "classpath:/templates/" + templateId + "/styles.css";
        Resource resource = resolver.getResource(path);
        if (!resource.exists()) {
            // Fallback lookup or scan
            log.warn("CSS stylesheet not found for template: {}, path: {}", templateId, path);
            return "";
        }

        try (InputStream is = resource.getInputStream()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("Failed to load CSS styles for template: {}", templateId, e);
            return "";
        }
    }
}
