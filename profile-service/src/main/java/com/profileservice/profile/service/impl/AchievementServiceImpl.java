package com.profileservice.profile.service.impl;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.CreateAchievementRequest;
import com.profileservice.profile.dto.request.UpdateAchievementRequest;
import com.profileservice.profile.dto.response.AchievementResponse;
import com.profileservice.profile.entity.Achievement;
import com.profileservice.profile.exception.ResourceNotFoundException;
import com.profileservice.profile.mapper.CareerMapper;
import com.profileservice.profile.repository.AchievementRepository;
import com.profileservice.profile.security.CurrentUserProvider;
import com.profileservice.profile.service.AchievementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Implementation of AchievementService.
 * All operations are scoped to the current authenticated user.
 */
@Service
public class AchievementServiceImpl implements AchievementService {

    private static final Logger log = LoggerFactory.getLogger(AchievementServiceImpl.class);

    private final AchievementRepository achievementRepository;
    private final CurrentUserProvider currentUserProvider;

    public AchievementServiceImpl(AchievementRepository achievementRepository,
                                  CurrentUserProvider currentUserProvider) {
        this.achievementRepository = achievementRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AchievementResponse> getAllAchievements() {
        UUID userId = currentUserProvider.getCurrentUserId();

        List<Achievement> achievements = achievementRepository
                .findAllByUserIdOrderByIsPinnedDescAchievementDateDesc(userId);

        log.debug("Retrieved {} achievements for userId: {}", achievements.size(), userId);

        return achievements.stream()
                .map(CareerMapper::toAchievementResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AchievementResponse getAchievementById(UUID id) {
        UUID userId = currentUserProvider.getCurrentUserId();

        Achievement achievement = achievementRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> {
                    log.warn("Achievement not found: id={}, userId={}", id, userId);
                    return new ResourceNotFoundException(AppConstants.ACHIEVEMENT_NOT_FOUND);
                });

        return CareerMapper.toAchievementResponse(achievement);
    }

    @Override
    @Transactional
    public AchievementResponse createAchievement(CreateAchievementRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();

        validateAchievementDate(request.getAchievementDate());

        Achievement achievement = CareerMapper.toAchievementEntity(request, userId);
        Achievement saved = achievementRepository.save(achievement);

        log.info("Achievement created: userId={}, achievementId={}, title={}",
                userId, saved.getId(), saved.getTitle());

        return CareerMapper.toAchievementResponse(saved);
    }

    @Override
    @Transactional
    public AchievementResponse updateAchievement(UUID id, UpdateAchievementRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();

        Achievement achievement = achievementRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> {
                    log.warn("Achievement not found for update: id={}, userId={}", id, userId);
                    return new ResourceNotFoundException(AppConstants.ACHIEVEMENT_NOT_FOUND);
                });

        applyPartialUpdate(achievement, request);

        validateAchievementDate(achievement.getAchievementDate());

        Achievement updated = achievementRepository.save(achievement);
        log.info("Achievement updated: userId={}, achievementId={}", userId, id);

        return CareerMapper.toAchievementResponse(updated);
    }

    @Override
    @Transactional
    public void deleteAchievement(UUID id) {
        UUID userId = currentUserProvider.getCurrentUserId();

        Achievement achievement = achievementRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> {
                    log.warn("Achievement not found for deletion: id={}, userId={}", id, userId);
                    return new ResourceNotFoundException(AppConstants.ACHIEVEMENT_NOT_FOUND);
                });

        achievementRepository.delete(achievement);
        log.info("Achievement deleted: userId={}, achievementId={}", userId, id);
    }

    /**
     * Validates that the achievementDate is not in the future.
     */
    private void validateAchievementDate(LocalDate achievementDate) {
        if (achievementDate != null && achievementDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(AppConstants.ACHIEVEMENT_DATE_FUTURE);
        }
    }

    /**
     * Applies only non-null fields from the request to the entity.
     */
    private void applyPartialUpdate(Achievement achievement, UpdateAchievementRequest request) {
        if (request.getTitle() != null) {
            achievement.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            achievement.setDescription(request.getDescription());
        }
        if (request.getIssuer() != null) {
            achievement.setIssuer(request.getIssuer());
        }
        if (request.getType() != null) {
            achievement.setType(request.getType());
        }
        if (request.getAchievementDate() != null) {
            achievement.setAchievementDate(request.getAchievementDate());
        }
        if (request.getCredentialUrl() != null) {
            achievement.setCredentialUrl(request.getCredentialUrl());
        }
        if (request.getIsPinned() != null) {
            achievement.setIsPinned(request.getIsPinned());
        }
    }
}
