package com.profileservice.profile.repository;

import com.profileservice.profile.entity.ProjectHighlight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for ProjectHighlight entity operations.
 */
@Repository
public interface ProjectHighlightRepository extends JpaRepository<ProjectHighlight, UUID> {

    List<ProjectHighlight> findAllByProjectIdOrderByDisplayOrderAsc(UUID projectId);
}
