package com.resumeservice.resume.repository;

import com.resumeservice.resume.entity.ResumeTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ResumeTemplate entity operations.
 */
@Repository
public interface ResumeTemplateRepository extends JpaRepository<ResumeTemplate, UUID> {

    List<ResumeTemplate> findAllByActiveTrueAndPublishedTrue();

    List<ResumeTemplate> findAllByActiveTrue();

    Optional<ResumeTemplate> findByName(String name);
}
