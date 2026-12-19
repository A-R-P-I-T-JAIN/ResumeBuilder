package com.profileservice.profile.repository;

import com.profileservice.profile.entity.ExperienceSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ExperienceSkill entity operations.
 */
@Repository
public interface ExperienceSkillRepository extends JpaRepository<ExperienceSkill, UUID> {

    List<ExperienceSkill> findAllByExperienceId(UUID experienceId);

    Optional<ExperienceSkill> findByExperienceIdAndSkillId(UUID experienceId, UUID skillId);

    boolean existsByExperienceIdAndSkillId(UUID experienceId, UUID skillId);
}
