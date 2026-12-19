package com.profileservice.profile.repository;

import com.profileservice.profile.entity.Certification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Certification entity operations.
 */
@Repository
public interface CertificationRepository extends JpaRepository<Certification, UUID> {

    List<Certification> findAllByUserIdOrderByIsPinnedDescIssueDateDesc(UUID userId);

    Optional<Certification> findByIdAndUserId(UUID id, UUID userId);
}
