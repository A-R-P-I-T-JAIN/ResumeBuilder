package com.profileservice.profile.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * Response DTO for skill details.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Skill details")
public class SkillResponse {

    private UUID id;
    private String name;
    private String description;
    private Boolean active;
    private UUID categoryId;
    private String categoryName;
}
