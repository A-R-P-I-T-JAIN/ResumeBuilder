package com.profileservice.profile.repository;

import com.profileservice.profile.entity.Skill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Skill entity operations.
 */
@Repository
public interface SkillRepository extends JpaRepository<Skill, UUID> {

    boolean existsByName(String name);

    Optional<Skill> findByName(String name);

    /**
     * Searches skills with optional filters for partial name match, category, and active status.
     * All filters are optional — passing null bypasses the filter.
     */
    @Query("SELECT s FROM Skill s WHERE " +
            "(:search IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
            "(:categoryId IS NULL OR s.categoryId = :categoryId) AND " +
            "(:active IS NULL OR s.active = :active)")
    Page<Skill> searchSkills(
            @Param("search") String search,
            @Param("categoryId") UUID categoryId,
            @Param("active") Boolean active,
            Pageable pageable);
}
