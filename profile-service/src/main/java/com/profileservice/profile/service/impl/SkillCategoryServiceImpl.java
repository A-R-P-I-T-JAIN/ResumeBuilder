package com.profileservice.profile.service.impl;

import com.profileservice.profile.dto.response.SkillCategoryResponse;
import com.profileservice.profile.mapper.SkillMapper;
import com.profileservice.profile.repository.SkillCategoryRepository;
import com.profileservice.profile.service.SkillCategoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of SkillCategoryService.
 */
@Service
public class SkillCategoryServiceImpl implements SkillCategoryService {

    private static final Logger log = LoggerFactory.getLogger(SkillCategoryServiceImpl.class);

    private final SkillCategoryRepository skillCategoryRepository;

    public SkillCategoryServiceImpl(SkillCategoryRepository skillCategoryRepository) {
        this.skillCategoryRepository = skillCategoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkillCategoryResponse> getAllActiveCategories() {
        log.debug("Retrieving all active skill categories");
        return skillCategoryRepository.findAllByActiveTrueOrderByDisplayOrderAsc()
                .stream()
                .map(SkillMapper::toCategoryResponse)
                .toList();
    }
}
