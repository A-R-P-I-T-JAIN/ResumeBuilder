package com.profileservice.profile.repository;

import com.profileservice.profile.entity.Education;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Education entity operations.
 */
@Repository
public interface EducationRepository extends JpaRepository<Education, UUID> {

    List<Education> findAllByUserIdOrderByEndDateDesc(UUID userId);

    Optional<Education> findByIdAndUserId(UUID id, UUID userId);

    boolean existsByIdAndUserId(UUID id, UUID userId);
}
