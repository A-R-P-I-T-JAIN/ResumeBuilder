package com.resumeservice.resume.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Model representing the complete structured AI-generated resume content.
 * Handled by Spring AI Structured Output and saved to the database.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeContent {

    private String summary;
    private List<ResumeEducation> education;
    private List<ResumeProject> projects;
    private List<ResumeExperience> experience;
    private List<ResumeSkill> skills;
    private List<ResumeAchievement> achievements;
    private List<ResumeCertification> certifications;
}
