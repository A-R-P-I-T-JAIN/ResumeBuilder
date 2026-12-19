package com.profileservice.profile.repository;

import com.profileservice.profile.entity.ProjectSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ProjectSkill entity operations.
 */
@Repository
public interface ProjectSkillRepository extends JpaRepository<ProjectSkill, UUID> {

    List<ProjectSkill> findAllByProjectId(UUID projectId);

    Optional<ProjectSkill> findByProjectIdAndSkillId(UUID projectId, UUID skillId);

    boolean existsByProjectIdAndSkillId(UUID projectId, UUID skillId);
}
