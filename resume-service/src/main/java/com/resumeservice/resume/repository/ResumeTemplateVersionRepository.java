package com.resumeservice.resume.repository;

import com.resumeservice.resume.entity.ResumeTemplateVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for ResumeTemplateVersion entity.
 */
@Repository
public interface ResumeTemplateVersionRepository extends JpaRepository<ResumeTemplateVersion, UUID> {

    List<ResumeTemplateVersion> findAllByTemplateIdOrderByCreatedAtDesc(UUID templateId);
}
