package com.profileservice.profile.mapper;

import com.profileservice.profile.dto.response.SkillCategoryResponse;
import com.profileservice.profile.dto.response.SkillResponse;
import com.profileservice.profile.dto.response.UserSkillResponse;
import com.profileservice.profile.entity.Skill;
import com.profileservice.profile.entity.SkillCategory;
import com.profileservice.profile.entity.UserSkill;

/**
 * Mapper utility for converting between skill entities and DTOs.
 */
public final class SkillMapper {

    private SkillMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a SkillCategory entity to a SkillCategoryResponse DTO.
     */
    public static SkillCategoryResponse toCategoryResponse(SkillCategory category) {
        return SkillCategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .icon(category.getIcon())
                .displayOrder(category.getDisplayOrder())
                .build();
    }

    /**
     * Converts a Skill entity to a SkillResponse DTO.
     */
    public static SkillResponse toSkillResponse(Skill skill) {
        SkillResponse.SkillResponseBuilder builder = SkillResponse.builder()
                .id(skill.getId())
                .name(skill.getName())
                .description(skill.getDescription())
                .active(skill.getActive())
                .categoryId(skill.getCategoryId());

        if (skill.getCategory() != null) {
            builder.categoryName(skill.getCategory().getName());
        }

        return builder.build();
    }

    /**
     * Converts a Skill entity to a SkillResponse DTO with an explicit category name.
     */
    public static SkillResponse toSkillResponse(Skill skill, String categoryName) {
        return SkillResponse.builder()
                .id(skill.getId())
                .name(skill.getName())
                .description(skill.getDescription())
                .active(skill.getActive())
                .categoryId(skill.getCategoryId())
                .categoryName(categoryName)
                .build();
    }

    /**
     * Converts a UserSkill entity to a UserSkillResponse DTO.
     * Requires the Skill (and its Category) to be loaded.
     */
    public static UserSkillResponse toUserSkillResponse(UserSkill userSkill) {
        UserSkillResponse.UserSkillResponseBuilder builder = UserSkillResponse.builder()
                .id(userSkill.getId())
                .skillId(userSkill.getSkillId())
                .isPinned(userSkill.getIsPinned())
                .createdAt(userSkill.getCreatedAt());

        if (userSkill.getSkill() != null) {
            builder.skillName(userSkill.getSkill().getName());
            if (userSkill.getSkill().getCategory() != null) {
                builder.categoryName(userSkill.getSkill().getCategory().getName());
            }
        }

        return builder.build();
    }
}
