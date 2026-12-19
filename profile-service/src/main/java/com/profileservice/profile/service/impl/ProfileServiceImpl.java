package com.profileservice.profile.service.impl;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.request.UpdateProfileRequest;
import com.profileservice.profile.dto.response.*;
import com.profileservice.profile.entity.UserProfile;
import com.profileservice.profile.exception.DuplicateResourceException;
import com.profileservice.profile.exception.ResourceNotFoundException;
import com.profileservice.profile.mapper.*;
import com.profileservice.profile.repository.*;
import com.profileservice.profile.security.CurrentUserProvider;
import com.profileservice.profile.service.ProfileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of ProfileService.
 * All operations are scoped to the current authenticated user.
 */
@Service
public class ProfileServiceImpl implements ProfileService {

    private static final Logger log = LoggerFactory.getLogger(ProfileServiceImpl.class);

    private final UserProfileRepository userProfileRepository;
    private final EducationRepository educationRepository;
    private final UserSkillRepository userSkillRepository;
    private final ProjectRepository projectRepository;
    private final ProjectHighlightRepository projectHighlightRepository;
    private final ProjectSkillRepository projectSkillRepository;
    private final ExperienceRepository experienceRepository;
    private final ExperienceHighlightRepository experienceHighlightRepository;
    private final ExperienceSkillRepository experienceSkillRepository;
    private final AchievementRepository achievementRepository;
    private final CertificationRepository certificationRepository;
    private final CurrentUserProvider currentUserProvider;

    public ProfileServiceImpl(UserProfileRepository userProfileRepository,
                              EducationRepository educationRepository,
                              UserSkillRepository userSkillRepository,
                              ProjectRepository projectRepository,
                              ProjectHighlightRepository projectHighlightRepository,
                              ProjectSkillRepository projectSkillRepository,
                              ExperienceRepository experienceRepository,
                              ExperienceHighlightRepository experienceHighlightRepository,
                              ExperienceSkillRepository experienceSkillRepository,
                              AchievementRepository achievementRepository,
                              CertificationRepository certificationRepository,
                              CurrentUserProvider currentUserProvider) {
        this.userProfileRepository = userProfileRepository;
        this.educationRepository = educationRepository;
        this.userSkillRepository = userSkillRepository;
        this.projectRepository = projectRepository;
        this.projectHighlightRepository = projectHighlightRepository;
        this.projectSkillRepository = projectSkillRepository;
        this.experienceRepository = experienceRepository;
        this.experienceHighlightRepository = experienceHighlightRepository;
        this.experienceSkillRepository = experienceSkillRepository;
        this.achievementRepository = achievementRepository;
        this.certificationRepository = certificationRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getMyProfile() {
        UUID userId = currentUserProvider.getCurrentUserId();

        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.warn("Profile not found for userId: {}", userId);
                    return new ResourceNotFoundException(AppConstants.PROFILE_NOT_FOUND);
                });

        log.debug("Profile retrieved for userId: {}", userId);
        return ProfileMapper.toProfileResponse(profile);
    }

    @Override
    @Transactional
    public UserProfileResponse updateMyProfile(UpdateProfileRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();

        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.warn("Profile not found for userId: {}", userId);
                    return new ResourceNotFoundException(AppConstants.PROFILE_NOT_FOUND);
                });

        applyPartialUpdate(profile, request);

        UserProfile updatedProfile = userProfileRepository.save(profile);
        log.info("Profile updated for userId: {}", userId);

        return ProfileMapper.toProfileResponse(updatedProfile);
    }

    @Override
    @Transactional
    public UserProfileResponse createMyProfile(UpdateProfileRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();

        if (userProfileRepository.existsByUserId(userId)) {
            log.warn("Profile already exists for userId: {}", userId);
            throw new DuplicateResourceException(AppConstants.DUPLICATE_PROFILE);
        }

        UserProfile profile = UserProfile.builder()
                .userId(userId)
                .onboardingCompleted(false)
                .build();

        if (request != null) {
            applyPartialUpdate(profile, request);
        }

        UserProfile savedProfile = userProfileRepository.save(profile);
        log.info("Profile created for userId: {}", userId);

        return ProfileMapper.toProfileResponse(savedProfile);
    }

    /**
     * Applies only non-null fields from the request to the entity.
     * This enables true PATCH semantics — fields not present in the request are untouched.
     */
    private void applyPartialUpdate(UserProfile profile, UpdateProfileRequest request) {
        if (request.getDisplayName() != null) {
            profile.setDisplayName(request.getDisplayName());
        }
        if (request.getHeadline() != null) {
            profile.setHeadline(request.getHeadline());
        }
        if (request.getPhone() != null) {
            profile.setPhone(request.getPhone());
        }
        if (request.getCity() != null) {
            profile.setCity(request.getCity());
        }
        if (request.getState() != null) {
            profile.setState(request.getState());
        }
        if (request.getCountry() != null) {
            profile.setCountry(request.getCountry());
        }
        if (request.getLinkedinUrl() != null) {
            profile.setLinkedinUrl(request.getLinkedinUrl());
        }
        if (request.getGithubUrl() != null) {
            profile.setGithubUrl(request.getGithubUrl());
        }
        if (request.getPortfolioUrl() != null) {
            profile.setPortfolioUrl(request.getPortfolioUrl());
        }
        if (request.getLeetcodeUrl() != null) {
            profile.setLeetcodeUrl(request.getLeetcodeUrl());
        }
        if (request.getCodeforcesUrl() != null) {
            profile.setCodeforcesUrl(request.getCodeforcesUrl());
        }
        if (request.getCodechefUrl() != null) {
            profile.setCodechefUrl(request.getCodechefUrl());
        }
        if (request.getHackerrankUrl() != null) {
            profile.setHackerrankUrl(request.getHackerrankUrl());
        }
        if (request.getAtcoderUrl() != null) {
            profile.setAtcoderUrl(request.getAtcoderUrl());
        }
        if (request.getGeeksforgeeksUrl() != null) {
            profile.setGeeksforgeeksUrl(request.getGeeksforgeeksUrl());
        }
        if (request.getProfileImageUrl() != null) {
            profile.setProfileImageUrl(request.getProfileImageUrl());
        }
        if (request.getSummary() != null) {
            profile.setSummary(request.getSummary());
        }
        if (request.getOnboardingCompleted() != null) {
            profile.setOnboardingCompleted(request.getOnboardingCompleted());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public MasterProfileResponse exportMasterProfile() {
        UUID userId = currentUserProvider.getCurrentUserId();
        log.info("Exporting aggregated master career profile for userId: {}", userId);

        com.profileservice.profile.entity.UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.warn("Profile not found for userId: {}", userId);
                    return new ResourceNotFoundException(AppConstants.PROFILE_NOT_FOUND);
                });

        UserProfileResponse profileResponse = ProfileMapper.toProfileResponse(profile);

        List<EducationResponse> education = educationRepository.findAllByUserIdOrderByEndDateDesc(userId)
                .stream()
                .map(ProfileMapper::toEducationResponse)
                .toList();

        List<UserSkillResponse> skills = userSkillRepository.findAllByUserId(userId)
                .stream()
                .map(SkillMapper::toUserSkillResponse)
                .toList();

        List<ProjectResponse> projects = projectRepository.findAllByUserIdOrderByIsPinnedDescUpdatedAtDesc(userId)
                .stream()
                .map(proj -> {
                    List<ProjectHighlightResponse> highlights = projectHighlightRepository.findAllByProjectIdOrderByDisplayOrderAsc(proj.getId())
                            .stream()
                            .map(ProjectMapper::toHighlightResponse)
                            .toList();
                    List<ProjectSkillResponse> projSkills = projectSkillRepository.findAllByProjectId(proj.getId())
                            .stream()
                            .map(ProjectMapper::toProjectSkillResponse)
                            .toList();
                    return ProjectMapper.toProjectDetailResponse(proj, highlights, projSkills);
                })
                .toList();

        List<ExperienceResponse> experience = experienceRepository.findAllByUserIdOrderByIsPinnedDescCurrentlyWorkingDescEndDateDesc(userId)
                .stream()
                .map(exp -> {
                    List<ExperienceHighlightResponse> highlights = experienceHighlightRepository.findAllByExperienceIdOrderByDisplayOrderAsc(exp.getId())
                            .stream()
                            .map(ExperienceMapper::toHighlightResponse)
                            .toList();
                    List<ExperienceSkillResponse> expSkills = experienceSkillRepository.findAllByExperienceId(exp.getId())
                            .stream()
                            .map(ExperienceMapper::toExperienceSkillResponse)
                            .toList();
                    return ExperienceMapper.toExperienceDetailResponse(exp, highlights, expSkills);
                })
                .toList();

        List<AchievementResponse> achievements = achievementRepository.findAllByUserIdOrderByIsPinnedDescAchievementDateDesc(userId)
                .stream()
                .map(CareerMapper::toAchievementResponse)
                .toList();

        List<CertificationResponse> certifications = certificationRepository.findAllByUserIdOrderByIsPinnedDescIssueDateDesc(userId)
                .stream()
                .map(CareerMapper::toCertificationResponse)
                .toList();

        return MasterProfileResponse.builder()
                .profile(profileResponse)
                .education(education)
                .skills(skills)
                .projects(projects)
                .experience(experience)
                .achievements(achievements)
                .certifications(certifications)
                .build();
    }
}
