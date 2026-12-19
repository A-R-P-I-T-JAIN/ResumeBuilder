package com.profileservice.profile.repository;

import com.profileservice.profile.entity.SkillCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for SkillCategory entity operations.
 */
@Repository
public interface SkillCategoryRepository extends JpaRepository<SkillCategory, UUID> {

    List<SkillCategory> findAllByActiveTrueOrderByDisplayOrderAsc();

    Optional<SkillCategory> findByName(String name);

    boolean existsByName(String name);
}
