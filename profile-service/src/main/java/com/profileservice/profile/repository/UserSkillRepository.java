package com.profileservice.profile.repository;

import com.profileservice.profile.entity.UserSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for UserSkill entity operations.
 */
@Repository
public interface UserSkillRepository extends JpaRepository<UserSkill, UUID> {

    List<UserSkill> findAllByUserId(UUID userId);

    Optional<UserSkill> findByIdAndUserId(UUID id, UUID userId);

    boolean existsByUserIdAndSkillId(UUID userId, UUID skillId);
}
