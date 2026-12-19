package com.profileservice.profile.service.impl;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.AddUserSkillRequest;
import com.profileservice.profile.dto.request.UpdateUserSkillRequest;
import com.profileservice.profile.dto.response.UserSkillGroupResponse;
import com.profileservice.profile.dto.response.UserSkillResponse;
import com.profileservice.profile.entity.Skill;
import com.profileservice.profile.entity.UserSkill;
import com.profileservice.profile.exception.DuplicateResourceException;
import com.profileservice.profile.exception.ResourceNotFoundException;
import com.profileservice.profile.mapper.SkillMapper;
import com.profileservice.profile.repository.SkillRepository;
import com.profileservice.profile.repository.UserSkillRepository;
import com.profileservice.profile.security.CurrentUserProvider;
import com.profileservice.profile.service.UserSkillService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Implementation of UserSkillService.
 * All operations are scoped to the current authenticated user.
 */
@Service
public class UserSkillServiceImpl implements UserSkillService {

    private static final Logger log = LoggerFactory.getLogger(UserSkillServiceImpl.class);

    private final UserSkillRepository userSkillRepository;
    private final SkillRepository skillRepository;
    private final CurrentUserProvider currentUserProvider;

    public UserSkillServiceImpl(UserSkillRepository userSkillRepository,
                                SkillRepository skillRepository,
                                CurrentUserProvider currentUserProvider) {
        this.userSkillRepository = userSkillRepository;
        this.skillRepository = skillRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserSkillGroupResponse> getMySkills() {
        UUID userId = currentUserProvider.getCurrentUserId();

        List<UserSkill> userSkills = userSkillRepository.findAllByUserId(userId);

        // Group by category name using a LinkedHashMap to preserve insertion order
        Map<String, List<UserSkillResponse>> grouped = new LinkedHashMap<>();

        for (UserSkill userSkill : userSkills) {
            UserSkillResponse response = SkillMapper.toUserSkillResponse(userSkill);
            String categoryName = response.getCategoryName() != null
                    ? response.getCategoryName() : "Uncategorized";
            grouped.computeIfAbsent(categoryName, k -> new ArrayList<>()).add(response);
        }

        List<UserSkillGroupResponse> result = grouped.entrySet().stream()
                .map(entry -> UserSkillGroupResponse.builder()
                        .categoryName(entry.getKey())
                        .skills(entry.getValue())
                        .build())
                .toList();

        log.debug("Retrieved {} skill groups for userId: {}", result.size(), userId);
        return result;
    }

    @Override
    @Transactional
    public UserSkillResponse addSkill(AddUserSkillRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();

        // Verify the master skill exists
        Skill skill = skillRepository.findById(request.getSkillId())
                .orElseThrow(() -> {
                    log.warn("Skill not found: {}", request.getSkillId());
                    return new ResourceNotFoundException(AppConstants.SKILL_NOT_FOUND);
                });

        // Check for duplicate
        if (userSkillRepository.existsByUserIdAndSkillId(userId, request.getSkillId())) {
            log.warn("Duplicate user skill: userId={}, skillId={}", userId, request.getSkillId());
            throw new DuplicateResourceException(AppConstants.DUPLICATE_USER_SKILL);
        }

        UserSkill userSkill = UserSkill.builder()
                .userId(userId)
                .skillId(request.getSkillId())
                .isPinned(request.getIsPinned() != null ? request.getIsPinned() : false)
                .build();

        UserSkill savedUserSkill = userSkillRepository.save(userSkill);

        // Set the skill reference for the mapper
        savedUserSkill.setSkill(skill);

        log.info("User skill added: userId={}, skillName={}", userId, skill.getName());
        return SkillMapper.toUserSkillResponse(savedUserSkill);
    }

    @Override
    @Transactional
    public UserSkillResponse updateSkill(UUID id, UpdateUserSkillRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();

        UserSkill userSkill = userSkillRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> {
                    log.warn("User skill not found: id={}, userId={}", id, userId);
                    return new ResourceNotFoundException(AppConstants.USER_SKILL_NOT_FOUND);
                });

        userSkill.setIsPinned(request.getIsPinned());
        UserSkill updatedUserSkill = userSkillRepository.save(userSkill);

        log.info("User skill pinned: userId={}, userSkillId={}, isPinned={}",
                userId, id, request.getIsPinned());
        return SkillMapper.toUserSkillResponse(updatedUserSkill);
    }

    @Override
    @Transactional
    public void removeSkill(UUID id) {
        UUID userId = currentUserProvider.getCurrentUserId();

        UserSkill userSkill = userSkillRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> {
                    log.warn("User skill not found for deletion: id={}, userId={}", id, userId);
                    return new ResourceNotFoundException(AppConstants.USER_SKILL_NOT_FOUND);
                });

        userSkillRepository.delete(userSkill);
        log.info("User skill removed: userId={}, userSkillId={}", userId, id);
    }
}
