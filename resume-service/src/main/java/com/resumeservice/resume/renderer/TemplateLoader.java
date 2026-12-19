package com.resumeservice.resume.renderer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeservice.resume.entity.ResumeTemplate;
import com.resumeservice.resume.repository.ResumeTemplateRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles loading, caching, and database syncing of resume templates from classpath filesystem.
 */
@Component
public class TemplateLoader {

    private static final Logger log = LoggerFactory.getLogger(TemplateLoader.class);

    private final ResumeTemplateRepository templateRepository;
    private final ObjectMapper objectMapper;
    private final jakarta.persistence.EntityManager entityManager;
    private final Map<String, Template> cache = new ConcurrentHashMap<>();

    public TemplateLoader(ResumeTemplateRepository templateRepository, 
                          ObjectMapper objectMapper,
                          jakarta.persistence.EntityManager entityManager) {
        this.templateRepository = templateRepository;
        this.objectMapper = objectMapper;
        this.entityManager = entityManager;
    }

    /**
     * Initializes the template loader, scanning classpath for template folders.
     */
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void loadTemplates() {
        log.info("Rendering Started: Scanning filesystem templates...");
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        try {
            Resource[] resources = resolver.getResources("classpath*:/templates/*/metadata.json");
            for (Resource resource : resources) {
                try {
                    String uriPath = resource.getURI().toString().replace('\\', '/');
                    int templatesIdx = uriPath.lastIndexOf("/templates/");
                    if (templatesIdx == -1) {
                        continue;
                    }
                    String relativePath = uriPath.substring(templatesIdx + "/templates/".length());
                    int slashIdx = relativePath.indexOf('/');
                    if (slashIdx == -1) {
                        continue;
                    }
                    String folderName = relativePath.substring(0, slashIdx);

                    // Load resources
                    String metadataContent = readResourceString(resolver, "classpath:/templates/" + folderName + "/metadata.json");
                    String schemaContent = readResourceString(resolver, "classpath:/templates/" + folderName + "/schema.json");
                    String htmlContent = readResourceString(resolver, "classpath:/templates/" + folderName + "/template.html");
                    String cssContent = readResourceString(resolver, "classpath:/templates/" + folderName + "/styles.css");

                    TemplateMetadata metadata = objectMapper.readValue(metadataContent, TemplateMetadata.class);

                    Template template = Template.builder()
                            .metadata(metadata)
                            .htmlTemplate(htmlContent)
                            .cssStyles(cssContent)
                            .schemaJson(schemaContent)
                            .build();

                    cache.put(metadata.getId(), template);
                    log.info("Template Loaded and Cached: id={}, name={}, version={}", 
                            metadata.getId(), metadata.getName(), metadata.getVersion());

                    // Sync database record
                    syncDatabase(metadata, htmlContent, cssContent, schemaContent);

                } catch (Exception ex) {
                    log.error("Failed to load template directory relative to resource: {}", resource.getFilename(), ex);
                }
            }
            log.info("Rendering Finished: Loaded {} templates successfully.", cache.size());
        } catch (IOException e) {
            log.error("Error reading templates folder from filesystem", e);
        }
    }

    /**
     * Retrieves a cached template by ID, falling back to the database on cache miss.
     */
    public Optional<Template> getTemplate(String id) {
        Template cached = cache.get(id);
        if (cached != null) {
            return Optional.of(cached);
        }

        try {
            UUID uuid = UUID.fromString(id);
            Optional<ResumeTemplate> dbTemplateOpt = templateRepository.findById(uuid);
            if (dbTemplateOpt.isPresent()) {
                ResumeTemplate dbTmpl = dbTemplateOpt.get();
                Template template = convertToTemplate(dbTmpl);
                cache.put(id, template);
                return Optional.of(template);
            }
        } catch (Exception e) {
            log.error("Failed to parse UUID or load template from database for id: {}", id, e);
        }
        return Optional.empty();
    }

    /**
     * Explicitly inserts or updates a template in the memory cache.
     */
    public void putTemplateInCache(ResumeTemplate dbTmpl) {
        if (dbTmpl != null && dbTmpl.getId() != null) {
            cache.put(dbTmpl.getId().toString(), convertToTemplate(dbTmpl));
            log.info("Template cached dynamically: id={}, name={}", dbTmpl.getId(), dbTmpl.getName());
        }
    }

    private Template convertToTemplate(ResumeTemplate dbTmpl) {
        return Template.builder()
                .metadata(TemplateMetadata.builder()
                        .id(dbTmpl.getId().toString())
                        .name(dbTmpl.getName())
                        .description(dbTmpl.getDescription())
                        .version(dbTmpl.getTemplateVersion())
                        .previewImage(dbTmpl.getPreviewImage())
                        .active(dbTmpl.getActive())
                        .build())
                .htmlTemplate(dbTmpl.getHtmlTemplate())
                .cssStyles(dbTmpl.getCssStyles())
                .schemaJson(dbTmpl.getSchemaJson())
                .build();
    }

    /**
     * Retrieves all cached templates.
     */
    public Collection<Template> getAllTemplates() {
        return cache.values();
    }

    private String readResourceString(ResourcePatternResolver resolver, String location) throws IOException {
        Resource resource = resolver.getResource(location);
        try (InputStream is = resource.getInputStream()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void syncDatabase(TemplateMetadata metadata, String html, String css, String schema) {
        UUID uuid = UUID.fromString(metadata.getId());
        Optional<ResumeTemplate> existing = templateRepository.findById(uuid);

        if (!existing.isPresent()) {
            entityManager.createNativeQuery(
                "INSERT INTO resume_templates (id, name, description, preview_image, schema_json, active, html_template, css_styles, template_version, thumbnail, created_at, updated_at) " +
                "VALUES (:id, :name, :description, :previewImage, :schemaJson, :active, :htmlTemplate, :cssStyles, :templateVersion, :thumbnail, :createdAt, :updatedAt)")
                .setParameter("id", uuid)
                .setParameter("name", metadata.getName())
                .setParameter("description", metadata.getDescription())
                .setParameter("previewImage", metadata.getPreviewImage())
                .setParameter("schemaJson", schema)
                .setParameter("active", metadata.isActive())
                .setParameter("htmlTemplate", html)
                .setParameter("cssStyles", css)
                .setParameter("templateVersion", metadata.getVersion())
                .setParameter("thumbnail", metadata.getPreviewImage())
                .setParameter("createdAt", java.time.LocalDateTime.now())
                .setParameter("updatedAt", java.time.LocalDateTime.now())
                .executeUpdate();
            log.info("Template inserted via native query: id={}, name={}", metadata.getId(), metadata.getName());
        } else {
            ResumeTemplate templateEntity = existing.get();
            templateEntity.setName(metadata.getName());
            templateEntity.setDescription(metadata.getDescription());
            templateEntity.setPreviewImage(metadata.getPreviewImage());
            templateEntity.setSchemaJson(schema);
            templateEntity.setActive(metadata.isActive());
            templateEntity.setHtmlTemplate(html);
            templateEntity.setCssStyles(css);
            templateEntity.setTemplateVersion(metadata.getVersion());
            templateEntity.setThumbnail(metadata.getPreviewImage());
            templateRepository.save(templateEntity);
            log.info("Template updated in database: id={}, name={}", metadata.getId(), metadata.getName());
        }
    }
}
