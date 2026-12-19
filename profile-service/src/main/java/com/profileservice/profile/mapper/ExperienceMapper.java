package com.profileservice.profile.mapper;

import com.profileservice.profile.dto.request.CreateExperienceRequest;
import com.profileservice.profile.dto.response.ExperienceHighlightResponse;
import com.profileservice.profile.dto.response.ExperienceResponse;
import com.profileservice.profile.dto.response.ExperienceSkillResponse;
import com.profileservice.profile.entity.Experience;
import com.profileservice.profile.entity.ExperienceHighlight;
import com.profileservice.profile.entity.ExperienceSkill;

import java.util.List;
import java.util.UUID;

/**
 * Mapper utility for converting between experience entities and DTOs.
 */
public final class ExperienceMapper {

    private ExperienceMapper() {
        // Prevent instantiation
    }

    /**
     * Converts an Experience entity to an ExperienceResponse DTO (without highlights/skills).
     */
    public static ExperienceResponse toExperienceResponse(Experience experience) {
        return ExperienceResponse.builder()
                .id(experience.getId())
                .userId(experience.getUserId())
                .company(experience.getCompany())
                .role(experience.getRole())
                .employmentType(experience.getEmploymentType())
                .location(experience.getLocation())
                .companyWebsite(experience.getCompanyWebsite())
                .overview(experience.getOverview())
                .currentlyWorking(experience.getCurrentlyWorking())
                .isPinned(experience.getIsPinned())
                .startDate(experience.getStartDate())
                .endDate(experience.getEndDate())
                .createdAt(experience.getCreatedAt())
                .updatedAt(experience.getUpdatedAt())
                .build();
    }

    /**
     * Converts an Experience entity to a full ExperienceResponse DTO (with highlights and skills).
     */
    public static ExperienceResponse toExperienceDetailResponse(Experience experience,
                                                                 List<ExperienceHighlightResponse> highlights,
                                                                 List<ExperienceSkillResponse> skills) {
        ExperienceResponse response = toExperienceResponse(experience);
        response.setHighlights(highlights);
        response.setSkills(skills);
        return response;
    }

    /**
     * Converts a CreateExperienceRequest DTO to an Experience entity.
     */
    public static Experience toExperienceEntity(CreateExperienceRequest request, UUID userId) {
        return Experience.builder()
                .userId(userId)
                .company(request.getCompany())
                .role(request.getRole())
                .employmentType(request.getEmploymentType())
                .location(request.getLocation())
                .companyWebsite(request.getCompanyWebsite())
                .overview(request.getOverview())
                .currentlyWorking(request.getCurrentlyWorking() != null ? request.getCurrentlyWorking() : false)
                .isPinned(request.getIsPinned() != null ? request.getIsPinned() : false)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .build();
    }

    /**
     * Converts an ExperienceHighlight entity to an ExperienceHighlightResponse DTO.
     */
    public static ExperienceHighlightResponse toHighlightResponse(ExperienceHighlight highlight) {
        return ExperienceHighlightResponse.builder()
                .id(highlight.getId())
                .experienceId(highlight.getExperienceId())
                .description(highlight.getDescription())
                .displayOrder(highlight.getDisplayOrder())
                .createdAt(highlight.getCreatedAt())
                .updatedAt(highlight.getUpdatedAt())
                .build();
    }

    /**
     * Converts an ExperienceSkill entity to an ExperienceSkillResponse DTO.
     */
    public static ExperienceSkillResponse toExperienceSkillResponse(ExperienceSkill experienceSkill) {
        ExperienceSkillResponse.ExperienceSkillResponseBuilder builder = ExperienceSkillResponse.builder()
                .id(experienceSkill.getId())
                .experienceId(experienceSkill.getExperienceId())
                .skillId(experienceSkill.getSkillId())
                .createdAt(experienceSkill.getCreatedAt());

        if (experienceSkill.getSkill() != null) {
            builder.skillName(experienceSkill.getSkill().getName());
            if (experienceSkill.getSkill().getCategory() != null) {
                builder.categoryName(experienceSkill.getSkill().getCategory().getName());
            }
        }

        return builder.build();
    }
}
