package com.profileservice.profile.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Aggregated Master Career Profile Response containing all user details.
 * Used as the single output parameter boundary DTO.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MasterProfileResponse {

    private UserProfileResponse profile;
    private List<EducationResponse> education;
    private List<UserSkillResponse> skills;
    private List<ProjectResponse> projects;
    private List<ExperienceResponse> experience;
    private List<AchievementResponse> achievements;
    private List<CertificationResponse> certifications;
}
