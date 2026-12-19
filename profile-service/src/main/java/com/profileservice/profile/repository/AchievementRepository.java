package com.profileservice.profile.repository;

import com.profileservice.profile.entity.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Achievement entity operations.
 */
@Repository
public interface AchievementRepository extends JpaRepository<Achievement, UUID> {

    List<Achievement> findAllByUserIdOrderByIsPinnedDescAchievementDateDesc(UUID userId);

    Optional<Achievement> findByIdAndUserId(UUID id, UUID userId);
}
