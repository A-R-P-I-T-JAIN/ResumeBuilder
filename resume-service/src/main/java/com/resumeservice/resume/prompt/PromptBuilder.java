package com.resumeservice.resume.prompt;

import com.resumeservice.resume.dto.client.MasterProfileResponse;
import org.springframework.stereotype.Component;

/**
 * Generic prompt builder (Deprecated in favor of dedicated prompt builders).
 */
@Deprecated
@Component
public class PromptBuilder {

    public String build(MasterProfileResponse profile, String templateName, String schemaJson) {
        return "Generic prompt generation placeholder for template: " + templateName;
    }
}
