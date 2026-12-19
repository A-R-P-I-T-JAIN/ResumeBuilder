package com.profileservice.profile.repository;

import com.profileservice.profile.entity.ExperienceHighlight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for ExperienceHighlight entity operations.
 */
@Repository
public interface ExperienceHighlightRepository extends JpaRepository<ExperienceHighlight, UUID> {

    List<ExperienceHighlight> findAllByExperienceIdOrderByDisplayOrderAsc(UUID experienceId);
}
