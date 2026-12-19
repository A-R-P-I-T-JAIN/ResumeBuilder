package com.resumeservice.resume.dto.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * DTO representing user skill mapping details.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkillDto {

    private UUID id;
    private UUID skillId;
    private String skillName;
    private String categoryName;
    private Boolean isPinned;
}
