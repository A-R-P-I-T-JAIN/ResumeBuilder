package com.resumeservice.resume.dto.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * DTO representing project details.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectDto {

    private UUID id;
    private String title;
    private String overview;
    private String githubUrl;
    private String liveUrl;
    private String projectType;
    private String status;
    private Boolean isPinned;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<ProjectHighlightDto> highlights;
    private List<ProjectSkillDto> skills;
}
