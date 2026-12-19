package com.profileservice.profile.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.profileservice.profile.entity.Skill;
import com.profileservice.profile.entity.SkillCategory;
import com.profileservice.profile.repository.SkillCategoryRepository;
import com.profileservice.profile.repository.SkillRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Startup seeder that initializes master skill categories and skills from skills.json.
 *
 * <p><strong>Idempotent:</strong> Only inserts records that don't already exist.
 * Running the application multiple times will never duplicate data.
 */
@Component
public class SkillDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SkillDataSeeder.class);

    private static final String SKILLS_JSON_PATH = "data/skills.json";

    /**
     * Ordered list of master categories with their display order.
     */
    private static final LinkedHashMap<String, Integer> CATEGORIES = new LinkedHashMap<>();

    static {
        CATEGORIES.put("Programming Languages", 1);
        CATEGORIES.put("Backend", 2);
        CATEGORIES.put("Frontend", 3);
        CATEGORIES.put("Database", 4);
        CATEGORIES.put("Cloud", 5);
        CATEGORIES.put("DevOps", 6);
        CATEGORIES.put("Messaging", 7);
        CATEGORIES.put("AI / ML", 8);
        CATEGORIES.put("Testing", 9);
        CATEGORIES.put("Version Control", 10);
        CATEGORIES.put("Operating Systems", 11);
        CATEGORIES.put("Tools", 12);
        CATEGORIES.put("Mobile", 13);
        CATEGORIES.put("Game Development", 14);
        CATEGORIES.put("Cyber Security", 15);
        CATEGORIES.put("Data Engineering", 16);
        CATEGORIES.put("Big Data", 17);
        CATEGORIES.put("Blockchain", 18);
    }

    private final SkillCategoryRepository skillCategoryRepository;
    private final SkillRepository skillRepository;
    private final ObjectMapper objectMapper;

    public SkillDataSeeder(SkillCategoryRepository skillCategoryRepository,
                           SkillRepository skillRepository,
                           ObjectMapper objectMapper) {
        this.skillCategoryRepository = skillCategoryRepository;
        this.skillRepository = skillRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedCategories();
        seedSkillsFromJson();
    }

    /**
     * Seeds master skill categories. Only inserts categories that don't already exist.
     */
    private void seedCategories() {
        int created = 0;

        for (Map.Entry<String, Integer> entry : CATEGORIES.entrySet()) {
            String name = entry.getKey();
            Integer displayOrder = entry.getValue();

            if (!skillCategoryRepository.existsByName(name)) {
                SkillCategory category = SkillCategory.builder()
                        .name(name)
                        .displayOrder(displayOrder)
                        .active(true)
                        .build();
                skillCategoryRepository.save(category);
                created++;
            }
        }

        if (created > 0) {
            log.info("Seeded {} new skill categories", created);
        } else {
            log.debug("All skill categories already exist, skipping seeding");
        }
    }

    /**
     * Reads skills.json and seeds skills, mapping each to its corresponding category.
     * Only inserts skills that don't already exist (by name).
     */
    private void seedSkillsFromJson() {
        try {
            InputStream inputStream = new ClassPathResource(SKILLS_JSON_PATH).getInputStream();
            List<SkillCategoryData> skillData = objectMapper.readValue(
                    inputStream, new TypeReference<List<SkillCategoryData>>() {});

            int created = 0;

            for (SkillCategoryData categoryData : skillData) {
                // Find the category by name
                SkillCategory category = skillCategoryRepository.findByName(categoryData.category())
                        .orElse(null);

                if (category == null) {
                    log.warn("Category '{}' not found in database, skipping skills",
                            categoryData.category());
                    continue;
                }

                UUID categoryId = category.getId();

                for (SkillData skill : categoryData.skills()) {
                    if (!skillRepository.existsByName(skill.name())) {
                        Skill entity = Skill.builder()
                                .categoryId(categoryId)
                                .name(skill.name())
                                .description(skill.description())
                                .active(true)
                                .build();
                        skillRepository.save(entity);
                        created++;
                    }
                }
            }

            if (created > 0) {
                log.info("Seeded {} new skills from skills.json", created);
            } else {
                log.debug("All skills already exist, skipping seeding");
            }

        } catch (Exception e) {
            log.error("Failed to seed skills from {}: {}", SKILLS_JSON_PATH, e.getMessage(), e);
        }
    }

    /**
     * JSON structure for a category group in skills.json.
     */
    private record SkillCategoryData(String category, List<SkillData> skills) {}

    /**
     * JSON structure for a single skill in skills.json.
     */
    private record SkillData(String name, String description) {}
}
