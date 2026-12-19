package com.resumeservice.resume.repository;

import com.resumeservice.resume.entity.Resume;
import com.resumeservice.resume.entity.ResumeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Resume entity operations.
 */
@Repository
public interface ResumeRepository extends JpaRepository<Resume, UUID> {

    List<Resume> findAllByUserId(UUID userId);

    List<Resume> findAllByUserIdAndStatusNot(UUID userId, ResumeStatus status);

    Optional<Resume> findByIdAndUserId(UUID id, UUID userId);
}

