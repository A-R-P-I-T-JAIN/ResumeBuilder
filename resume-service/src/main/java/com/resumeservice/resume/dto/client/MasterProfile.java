package com.resumeservice.resume.dto.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Aggregated Master Career Profile containing all user information
 * returned by the Profile Service.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MasterProfile {

    private UserProfileDto profile;
    private List<EducationDto> education;
    private List<SkillDto> skills;
    private List<ProjectDto> projects;
    private List<ExperienceDto> experience;
    private List<AchievementDto> achievements;
    private List<CertificationDto> certifications;
}
