package com.resumeservice.resume.dto.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Aggregated Master Career Profile Response containing all user details.
 * Used as the single input parameter boundary DTO from the Profile Service.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MasterProfileResponse {

    private UserProfileDto profile;
    private List<EducationDto> education;
    private List<SkillDto> skills;
    private List<ProjectDto> projects;
    private List<ExperienceDto> experience;
    private List<AchievementDto> achievements;
    private List<CertificationDto> certifications;
}
