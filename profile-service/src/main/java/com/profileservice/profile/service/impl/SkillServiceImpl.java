package com.profileservice.profile.service.impl;

import com.profileservice.profile.constant.AppConstants;
import com.profileservice.profile.dto.response.SkillResponse;
import com.profileservice.profile.entity.Skill;
import com.profileservice.profile.exception.ResourceNotFoundException;
import com.profileservice.profile.mapper.SkillMapper;
import com.profileservice.profile.repository.SkillRepository;
import com.profileservice.profile.service.SkillService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Implementation of SkillService.
 */
@Service
public class SkillServiceImpl implements SkillService {

    private static final Logger log = LoggerFactory.getLogger(SkillServiceImpl.class);

    private final SkillRepository skillRepository;

    public SkillServiceImpl(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SkillResponse> searchSkills(int page, int size, String search,
                                            UUID categoryId, Boolean active) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("name").ascending());

        Page<Skill> skills = skillRepository.searchSkills(search, categoryId, active, pageRequest);
        log.debug("Skills search returned {} results (page {}/{})",
                skills.getNumberOfElements(), page, skills.getTotalPages());

        return skills.map(SkillMapper::toSkillResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public SkillResponse getSkillById(UUID id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Skill not found: {}", id);
                    return new ResourceNotFoundException(AppConstants.SKILL_NOT_FOUND);
                });

        return SkillMapper.toSkillResponse(skill);
    }
}
