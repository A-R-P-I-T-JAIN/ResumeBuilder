package com.resumeservice.resume.controller;

import com.resumeservice.resume.constant.AppConstants;
import com.resumeservice.resume.dto.request.CreateResumeRequest;
import com.resumeservice.resume.dto.request.UpdateResumeRequest;
import com.resumeservice.resume.dto.request.OptimizationRequest;
import com.resumeservice.resume.dto.response.ApiResponse;
import com.resumeservice.resume.dto.response.ResumeResponse;
import com.resumeservice.resume.dto.response.ResumeStatusResponse;
import com.resumeservice.resume.dto.response.ResumeTemplateResponse;
import com.resumeservice.resume.entity.Resume;
import com.resumeservice.resume.entity.ResumeTemplate;
import com.resumeservice.resume.exception.ResourceNotFoundException;
import com.resumeservice.resume.exception.UnauthorizedAccessException;
import com.resumeservice.resume.mapper.ResumeMapper;
import com.resumeservice.resume.model.AtsAnalysis;
import com.resumeservice.resume.repository.ResumeRepository;
import com.resumeservice.resume.repository.ResumeTemplateRepository;
import com.resumeservice.resume.repository.ResumeTemplateVersionRepository;
import com.resumeservice.resume.renderer.RendererFactory;
import com.resumeservice.resume.renderer.ResumeRenderer;
import com.resumeservice.resume.renderer.TemplateLoader;
import com.resumeservice.resume.renderer.HtmlRenderer;
import com.resumeservice.resume.renderer.Template;
import com.resumeservice.resume.renderer.TemplateMetadata;
import com.resumeservice.resume.entity.ResumeTemplateVersion;
import com.resumeservice.resume.model.ResumeContent;
import com.resumeservice.resume.security.CurrentUserProvider;
import com.resumeservice.resume.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for resume operations.
 */
@RestController
@RequestMapping(AppConstants.RESUME_BASE_PATH)
@Tag(name = "Resumes", description = "Resume management endpoints")
public class ResumeController {

    private final ResumeService resumeService;
    private final com.resumeservice.resume.service.ResumeGenerationService resumeGenerationService;
    private final com.resumeservice.resume.service.ResumeOptimizationService resumeOptimizationService;
    private final ResumeTemplateRepository templateRepository;
    private final ResumeRepository resumeRepository;
    private final RendererFactory rendererFactory;
    private final CurrentUserProvider currentUserProvider;
    private final ResumeTemplateVersionRepository templateVersionRepository;
    private final TemplateLoader templateLoader;
    private final HtmlRenderer htmlRenderer;

    public ResumeController(ResumeService resumeService,
                            com.resumeservice.resume.service.ResumeGenerationService resumeGenerationService,
                            com.resumeservice.resume.service.ResumeOptimizationService resumeOptimizationService,
                            ResumeTemplateRepository templateRepository,
                            ResumeRepository resumeRepository,
                            RendererFactory rendererFactory,
                            CurrentUserProvider currentUserProvider,
                            ResumeTemplateVersionRepository templateVersionRepository,
                            TemplateLoader templateLoader,
                            HtmlRenderer htmlRenderer) {
        this.resumeService = resumeService;
        this.resumeGenerationService = resumeGenerationService;
        this.resumeOptimizationService = resumeOptimizationService;
        this.templateRepository = templateRepository;
        this.resumeRepository = resumeRepository;
        this.rendererFactory = rendererFactory;
        this.currentUserProvider = currentUserProvider;
        this.templateVersionRepository = templateVersionRepository;
        this.templateLoader = templateLoader;
        this.htmlRenderer = htmlRenderer;
    }

    /**
     * GET /api/resume/v1
     * Returns all resumes of the authenticated user.
     */
    @GetMapping
    @Operation(summary = "Get all resumes",
            description = "Retrieves all resumes owned by the authenticated user")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resumes retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<ApiResponse<List<ResumeResponse>>> getAllResumes() {
        List<ResumeResponse> resumes = resumeService.getAllResumes();
        return ResponseEntity.ok(ApiResponse.success(AppConstants.RESUMES_RETRIEVED, resumes));
    }

    /**
     * GET /api/resume/v1/{id}
     * Returns details of a resume by ID.
     */
    @GetMapping(AppConstants.ID_PATH)
    @Operation(summary = "Get resume by ID",
            description = "Retrieves complete details for a specific resume owned by the authenticated user")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resume retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resume not found")
    })
    public ResponseEntity<ApiResponse<ResumeResponse>> getResumeById(
            @Parameter(description = "Resume ID") @PathVariable UUID id) {

        ResumeResponse resume = resumeService.getResumeById(id);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.RESUME_RETRIEVED, resume));
    }

    /**
     * POST /api/resume/v1
     * Creates an empty resume for the authenticated user.
     */
    @PostMapping 
    @Operation(summary = "Create empty resume",
            description = "Initializes a new empty resume record under DRAFT status")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resume created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed / Template inactive"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Template not found")
    })
    public ResponseEntity<ApiResponse<ResumeResponse>> createResume(
            @Valid @RequestBody CreateResumeRequest request) {

        ResumeResponse resume = resumeService.createResume(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(AppConstants.RESUME_CREATED, resume));
    }

    /**
     * PATCH /api/resume/v1/{id}
     * Updates the title of an existing resume.
     */
    @PatchMapping(AppConstants.ID_PATH)
    @Operation(summary = "Update resume title",
            description = "Updates the title of a specific resume")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resume updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resume not found")
    })
    public ResponseEntity<ApiResponse<ResumeResponse>> updateResumeTitle(
            @Parameter(description = "Resume ID") @PathVariable UUID id,
            @Valid @RequestBody UpdateResumeRequest request) {

        ResumeResponse resume = resumeService.updateResumeTitle(id, request);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.RESUME_UPDATED, resume));
    }

    /**
     * DELETE /api/resume/v1/{id}
     * Soft-deletes a resume by archiving it.
     */
    @DeleteMapping(AppConstants.ID_PATH)
    @Operation(summary = "Archive resume",
            description = "Soft-deletes a resume by shifting its status to ARCHIVED")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resume archived successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resume not found")
    })
    public ResponseEntity<ApiResponse<Void>> deleteResume(
            @Parameter(description = "Resume ID") @PathVariable UUID id) {

        resumeService.archiveResume(id);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.RESUME_ARCHIVED));
    }

    /**
     * POST /api/resume/v1/{id}/generate
     * Starts background resume generation.
     */
    @PostMapping("/{id}/generate")
    @Operation(summary = "Generate resume",
            description = "Triggers asynchronous background resume generation. Resume must be in DRAFT or FAILED state.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "202", description = "Generation started successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid resume state"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resume not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Generation already in progress")
    })
    public ResponseEntity<ApiResponse<Void>> generateResume(
            @Parameter(description = "Resume ID") @PathVariable UUID id,
            @RequestBody(required = false) OptimizationRequest request) {

        String jobDescription = request != null ? request.getJobDescription() : null;
        resumeGenerationService.startGeneration(id, jobDescription);
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(ApiResponse.success("Generation Started Successfully"));
    }

    /**
     * GET /api/resume/v1/{id}/status
     * Returns resume status details.
     */
    @GetMapping("/{id}/status")
    @Operation(summary = "Get resume generation status",
            description = "Retrieves the current generation status of a specific resume")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Status retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resume not found")
    })
    public ResponseEntity<ApiResponse<ResumeStatusResponse>> getResumeStatus(
            @Parameter(description = "Resume ID") @PathVariable UUID id) {

        ResumeStatusResponse status = resumeService.getResumeStatus(id);
        return ResponseEntity.ok(ApiResponse.success("Status retrieved successfully", status));
    }

    /**
     * POST /api/resume/v1/{id}/optimize-summary
     * Optimizes the resume summary.
     */
    @PostMapping("/{id}/optimize-summary")
    @Operation(summary = "Optimize resume summary",
            description = "Optimizes only the summary text block using AI. Accepts target job description inside payload.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Summary optimized successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resume not found")
    })
    public ResponseEntity<ApiResponse<ResumeResponse>> optimizeSummary(
            @Parameter(description = "Resume ID") @PathVariable UUID id,
            @RequestBody(required = false) OptimizationRequest request) {

        String jobDescription = request != null ? request.getJobDescription() : null;
        ResumeResponse optimized = resumeOptimizationService.optimizeSummary(id, jobDescription);
        return ResponseEntity.ok(ApiResponse.success("Summary Optimized Successfully", optimized));
    }

    /**
     * POST /api/resume/v1/{id}/optimize-project/{projectIndex}
     * Optimizes a single project.
     */
    @PostMapping("/{id}/optimize-project/{projectIndex}")
    @Operation(summary = "Optimize project details",
            description = "Optimizes highlights and phrasing for a specific project index. Accepts target job description inside payload.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Project optimized successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid project index"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resume not found")
    })
    public ResponseEntity<ApiResponse<ResumeResponse>> optimizeProject(
            @Parameter(description = "Resume ID") @PathVariable UUID id,
            @Parameter(description = "Project index in resume project list") @PathVariable int projectIndex,
            @RequestBody(required = false) OptimizationRequest request) {

        String jobDescription = request != null ? request.getJobDescription() : null;
        ResumeResponse optimized = resumeOptimizationService.optimizeProject(id, projectIndex, jobDescription);
        return ResponseEntity.ok(ApiResponse.success("Project Optimized Successfully", optimized));
    }

    /**
     * POST /api/resume/v1/{id}/optimize-experience/{experienceIndex}
     * Optimizes a single experience.
     */
    @PostMapping("/{id}/optimize-experience/{experienceIndex}")
    @Operation(summary = "Optimize experience details",
            description = "Optimizes highlights and phrasing for a specific professional experience index. Accepts target job description inside payload.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Experience optimized successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid experience index"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resume not found")
    })
    public ResponseEntity<ApiResponse<ResumeResponse>> optimizeExperience(
            @Parameter(description = "Resume ID") @PathVariable UUID id,
            @Parameter(description = "Experience index in resume experience list") @PathVariable int experienceIndex,
            @RequestBody(required = false) OptimizationRequest request) {

        String jobDescription = request != null ? request.getJobDescription() : null;
        ResumeResponse optimized = resumeOptimizationService.optimizeExperience(id, experienceIndex, jobDescription);
        return ResponseEntity.ok(ApiResponse.success("Experience Optimized Successfully", optimized));
    }

    /**
     * POST /api/resume/v1/{id}/optimize
     * Fully optimizes the entire resume.
     */
    @PostMapping("/{id}/optimize")
    @Operation(summary = "Optimize entire resume",
            description = "Aligns all resume sections matching the provided target job description.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resume optimized successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid payload"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resume not found")
    })
    public ResponseEntity<ApiResponse<ResumeResponse>> optimizeEntireResume(
            @Parameter(description = "Resume ID") @PathVariable UUID id,
            @Valid @RequestBody OptimizationRequest request) {

        ResumeResponse optimized = resumeOptimizationService.optimizeEntireResume(id, request.getJobDescription());
        return ResponseEntity.ok(ApiResponse.success("Resume Optimized Successfully", optimized));
    }

    /**
     * POST /api/resume/v1/{id}/ats-analysis
     * Performs ATS match scanning and scoring.
     */
    @PostMapping("/{id}/ats-analysis")
    @Operation(summary = "ATS Match Analysis",
            description = "Analyzes the resume content against a target job description and returns keywords match statistics and alignment score.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "ATS scan completed successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid payload"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resume not found")
    })
    public ResponseEntity<ApiResponse<AtsAnalysis>> analyzeResume(
            @Parameter(description = "Resume ID") @PathVariable UUID id,
            @Valid @RequestBody OptimizationRequest request) {

        AtsAnalysis analysis = resumeOptimizationService.analyzeResume(id, request.getJobDescription());
        return ResponseEntity.ok(ApiResponse.success("ATS Scan Completed Successfully", analysis));
    }

    /**
     * GET /api/resume/v1/templates
     * Returns all active templates.
     */
    @GetMapping("/templates")
    @Operation(summary = "Get all active templates",
            description = "Retrieves a list of all active resume templates available for use.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Templates retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<ApiResponse<List<ResumeTemplateResponse>>> getTemplates() {
        List<ResumeTemplateResponse> templates = templateRepository.findAllByActiveTrueAndPublishedTrue().stream()
                .map(ResumeMapper::toTemplateResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.success("Templates retrieved successfully", templates));
    }

    /**
     * GET /api/resume/v1/templates/{id}
     * Returns details of a specific template.
     */
    @GetMapping("/templates/{id}")
    @Operation(summary = "Get template details",
            description = "Retrieves details and schema definition of a specific resume template.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Template retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Template not found")
    })
    public ResponseEntity<ApiResponse<ResumeTemplateResponse>> getTemplateById(
            @Parameter(description = "Template ID") @PathVariable UUID id) {
        ResumeTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Template not found with ID: " + id));
        return ResponseEntity.ok(ApiResponse.success("Template retrieved successfully", ResumeMapper.toTemplateResponse(template)));
    }

    /**
     * POST /api/resume/v1/{id}/render
     * Compiles the resume content into HTML.
     */
    @PostMapping(value = "/{id}/render", produces = MediaType.TEXT_HTML_VALUE)
    @Operation(summary = "Render resume to HTML",
            description = "Compiles the resume details, user profile, and template layout into print-friendly semantic HTML.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resume rendered successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resume not found")
    })
    public ResponseEntity<String> renderResume(
            @Parameter(description = "Resume ID") @PathVariable UUID id,
            @Parameter(description = "Optional Template ID override") @RequestParam(required = false) UUID templateId) {
        UUID userId = currentUserProvider.getCurrentUserId();
        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found with ID: " + id));

        if (!resume.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException(AppConstants.UNAUTHORIZED_ACCESS);
        }

        UUID targetTemplateId = (templateId != null) ? templateId : resume.getTemplateId();
        ResumeRenderer renderer = rendererFactory.getRenderer(targetTemplateId.toString());
        String renderedHtml = renderer.renderHtml(resume);

        return ResponseEntity.ok(renderedHtml);
    }

    /**
     * PUT /api/resume/v1/{id}/template
     * Updates the template ID of an existing resume.
     */
    @PutMapping("/{id}/template")
    @Operation(summary = "Update resume template",
            description = "Updates the template ID of a specific resume")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Template updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resume/Template not found")
    })
    public ResponseEntity<ApiResponse<ResumeResponse>> updateResumeTemplate(
            @Parameter(description = "Resume ID") @PathVariable UUID id,
            @Parameter(description = "New Template ID") @RequestParam UUID templateId) {
        UUID userId = currentUserProvider.getCurrentUserId();
        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found with ID: " + id));

        if (!resume.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException(AppConstants.UNAUTHORIZED_ACCESS);
        }

        if (!templateRepository.existsById(templateId)) {
            throw new ResourceNotFoundException("Template not found with ID: " + templateId);
        }

        resume.setTemplateId(templateId);
        Resume updated = resumeRepository.save(resume);

        ResumeResponse response = ResumeMapper.toResponse(updated);
        return ResponseEntity.ok(ApiResponse.success("Template updated successfully", response));
    }

    private void verifyAdmin() {
        String role = currentUserProvider.getCurrentUserRole();
        String email = currentUserProvider.getCurrentUserEmail();
        System.out.println("DEBUG verifyAdmin -> role: '" + role + "', email: '" + email + "'");
        if (role == null || !role.equalsIgnoreCase("ADMIN")) {
            // Fallback to check email for existing session tokens without role claim
            if (email == null || (!email.equalsIgnoreCase("admin@example.com") && 
                                  !email.toLowerCase().contains("admin") && 
                                  !email.toLowerCase().endsWith("@resumebuilder.com"))) {
                System.out.println("DEBUG verifyAdmin -> Access Denied: role is " + role + " and email is " + email);
                throw new UnauthorizedAccessException("Access denied. Admin privileges required.");
            }
        }
    }

    /**
     * GET /api/resume/v1/templates/all
     * Returns all templates (active, inactive, draft, published). Admin only.
     */
    @GetMapping("/templates/all")
    @Operation(summary = "Get all templates (Admin)", description = "Retrieves all templates regardless of active/published status.")
    public ResponseEntity<ApiResponse<List<ResumeTemplateResponse>>> getAllTemplatesAdmin() {
        verifyAdmin();
        List<ResumeTemplateResponse> templates = templateRepository.findAll().stream()
                .map(ResumeMapper::toTemplateResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.success("All templates retrieved successfully", templates));
    }

    /**
     * POST /api/resume/v1/templates
     * Creates a new template. Admin only.
     */
    @PostMapping("/templates")
    @Operation(summary = "Create a template", description = "Creates a new resume template from metadata, layout, and styles.")
    public ResponseEntity<ApiResponse<ResumeTemplateResponse>> createTemplate(@RequestBody @Valid ResumeTemplateResponse request) {
        verifyAdmin();
        ResumeTemplate template = ResumeTemplate.builder()
                .name(request.getName())
                .description(request.getDescription())
                .previewImage(request.getPreviewImage())
                .thumbnail(request.getThumbnail())
                .schemaJson(request.getSchemaJson())
                .active(request.getActive() != null ? request.getActive() : true)
                .published(request.getPublished() != null ? request.getPublished() : false)
                .htmlTemplate(request.getHtmlTemplate())
                .cssStyles(request.getCssStyles())
                .filesJson(request.getFilesJson())
                .draftFilesJson(request.getFilesJson() != null ? request.getFilesJson() : request.getDraftFilesJson())
                .draftHtmlTemplate(request.getHtmlTemplate())
                .draftCssStyles(request.getCssStyles())
                .draftSchemaJson(request.getSchemaJson())
                .templateVersion(request.getTemplateVersion() != null ? request.getTemplateVersion() : "1.0.0")
                .build();

        ResumeTemplate saved = templateRepository.save(template);
        templateLoader.putTemplateInCache(saved);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Template created successfully", ResumeMapper.toTemplateResponse(saved)));
    }

    /**
     * PUT /api/resume/v1/templates/{id}
     * Updates an existing template draft. Admin only.
     */
    @PutMapping("/templates/{id}")
    @Operation(summary = "Update template draft", description = "Saves edits to a template's draft layout, stylesheet, or settings.")
    public ResponseEntity<ApiResponse<ResumeTemplateResponse>> updateTemplateDraft(
            @PathVariable UUID id,
            @RequestBody @Valid ResumeTemplateResponse request) {
        verifyAdmin();
        ResumeTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Template not found with ID: " + id));

        template.setName(request.getName());
        template.setDescription(request.getDescription());
        if (request.getPreviewImage() != null) {
            template.setPreviewImage(request.getPreviewImage());
            template.setThumbnail(request.getPreviewImage());
        }
        if (request.getActive() != null) {
            template.setActive(request.getActive());
        }
        
        // Save to draft columns
        template.setDraftHtmlTemplate(request.getHtmlTemplate());
        template.setDraftCssStyles(request.getCssStyles());
        template.setDraftSchemaJson(request.getSchemaJson());
        template.setDraftFilesJson(request.getDraftFilesJson());

        // Also update main layout so it renders dynamically in preview if cache miss
        template.setHtmlTemplate(request.getHtmlTemplate());
        template.setCssStyles(request.getCssStyles());
        template.setSchemaJson(request.getSchemaJson());
        if (request.getFilesJson() != null) {
            template.setFilesJson(request.getFilesJson());
        }

        ResumeTemplate saved = templateRepository.save(template);
        templateLoader.putTemplateInCache(saved);

        return ResponseEntity.ok(ApiResponse.success("Template draft saved successfully", ResumeMapper.toTemplateResponse(saved)));
    }

    /**
     * POST /api/resume/v1/templates/{id}/publish
     * Promotes draft changes to published state and records a history snapshot. Admin only.
     */
    @PostMapping("/templates/{id}/publish")
    @Operation(summary = "Publish template draft", description = "Copies draft modifications to active layout and creates a new version snapshot.")
    public ResponseEntity<ApiResponse<ResumeTemplateResponse>> publishTemplate(
            @PathVariable UUID id,
            @RequestParam(required = false, defaultValue = "Publish changes") String changeDescription) {
        verifyAdmin();
        ResumeTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Template not found with ID: " + id));

        // Use drafts or fallback
        String html = template.getDraftHtmlTemplate() != null ? template.getDraftHtmlTemplate() : template.getHtmlTemplate();
        String css = template.getDraftCssStyles() != null ? template.getDraftCssStyles() : template.getCssStyles();
        String schema = template.getDraftSchemaJson() != null ? template.getDraftSchemaJson() : template.getSchemaJson();

        // Increment version minor index
        String currentVer = template.getTemplateVersion();
        String nextVer = "1.0.0";
        if (currentVer != null && currentVer.contains(".")) {
            try {
                String[] parts = currentVer.split("\\.");
                int lastPart = Integer.parseInt(parts[parts.length - 1]);
                parts[parts.length - 1] = String.valueOf(lastPart + 1);
                nextVer = String.join(".", parts);
            } catch (Exception e) {
                nextVer = currentVer + ".1";
            }
        }

        String filesJson = template.getDraftFilesJson() != null ? template.getDraftFilesJson() : template.getFilesJson();
        template.setHtmlTemplate(html);
        template.setCssStyles(css);
        template.setSchemaJson(schema);
        template.setFilesJson(filesJson);
        template.setTemplateVersion(nextVer);
        template.setPublished(true);

        ResumeTemplate saved = templateRepository.save(template);
        templateLoader.putTemplateInCache(saved);

        // Record history snapshot
        ResumeTemplateVersion version = ResumeTemplateVersion.builder()
                .templateId(id)
                .htmlTemplate(html)
                .cssStyles(css)
                .schemaJson(schema)
                .filesJson(filesJson)
                .templateVersion(nextVer)
                .changeDescription(changeDescription)
                .author(currentUserProvider.getCurrentUserEmail())
                .build();
        templateVersionRepository.save(version);

        return ResponseEntity.ok(ApiResponse.success("Template published successfully as version " + nextVer, ResumeMapper.toTemplateResponse(saved)));
    }

    /**
     * POST /api/resume/v1/templates/{id}/duplicate
     * Duplicates a template. Admin only.
     */
    @PostMapping("/templates/{id}/duplicate")
    @Operation(summary = "Duplicate a template", description = "Creates a clone of the template.")
    public ResponseEntity<ApiResponse<ResumeTemplateResponse>> duplicateTemplate(@PathVariable UUID id) {
        verifyAdmin();
        ResumeTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Template not found with ID: " + id));

        ResumeTemplate clone = ResumeTemplate.builder()
                .name(template.getName() + " (Copy)")
                .description(template.getDescription())
                .previewImage(template.getPreviewImage())
                .thumbnail(template.getThumbnail())
                .schemaJson(template.getSchemaJson())
                .active(template.getActive())
                .published(false) // Duplicate starts as draft/unpublished
                .htmlTemplate(template.getHtmlTemplate())
                .cssStyles(template.getCssStyles())
                .filesJson(template.getFilesJson())
                .draftFilesJson(template.getDraftFilesJson() != null ? template.getDraftFilesJson() : template.getFilesJson())
                .draftHtmlTemplate(template.getHtmlTemplate())
                .draftCssStyles(template.getCssStyles())
                .draftSchemaJson(template.getSchemaJson())
                .templateVersion("1.0.0")
                .build();

        ResumeTemplate saved = templateRepository.save(clone);
        templateLoader.putTemplateInCache(saved);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Template duplicated successfully", ResumeMapper.toTemplateResponse(saved)));
    }

    /**
     * GET /api/resume/v1/templates/{id}/versions
     * Retrieves version history for a template. Admin only.
     */
    @GetMapping("/templates/{id}/versions")
    @Operation(summary = "Get template versions", description = "Retrieves a list of all historical version snapshots.")
    public ResponseEntity<ApiResponse<List<ResumeTemplateVersion>>> getTemplateVersions(@PathVariable UUID id) {
        verifyAdmin();
        List<ResumeTemplateVersion> versions = templateVersionRepository.findAllByTemplateIdOrderByCreatedAtDesc(id);
        return ResponseEntity.ok(ApiResponse.success("Template versions retrieved successfully", versions));
    }

    /**
     * POST /api/resume/v1/templates/{id}/rollback/{versionId}
     * Rolls back a template to a specific historical version. Admin only.
     */
    @PostMapping("/templates/{id}/rollback/{versionId}")
    @Operation(summary = "Roll back template version", description = "Restores the template layout and stylesheet to a historical version.")
    public ResponseEntity<ApiResponse<ResumeTemplateResponse>> rollbackTemplate(
            @PathVariable UUID id,
            @PathVariable UUID versionId) {
        verifyAdmin();
        ResumeTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Template not found with ID: " + id));

        ResumeTemplateVersion version = templateVersionRepository.findById(versionId)
                .orElseThrow(() -> new ResourceNotFoundException("Version snapshot not found with ID: " + versionId));

        if (!version.getTemplateId().equals(id)) {
            throw new IllegalArgumentException("Version snapshot does not belong to the requested template.");
        }

        template.setHtmlTemplate(version.getHtmlTemplate());
        template.setCssStyles(version.getCssStyles());
        template.setSchemaJson(version.getSchemaJson());
        template.setFilesJson(version.getFilesJson());
        template.setDraftHtmlTemplate(version.getHtmlTemplate());
        template.setDraftCssStyles(version.getCssStyles());
        template.setDraftSchemaJson(version.getSchemaJson());
        template.setDraftFilesJson(version.getFilesJson());
        template.setTemplateVersion(version.getTemplateVersion());

        ResumeTemplate saved = templateRepository.save(template);
        templateLoader.putTemplateInCache(saved);

        return ResponseEntity.ok(ApiResponse.success("Template successfully rolled back to version " + version.getTemplateVersion(), ResumeMapper.toTemplateResponse(saved)));
    }

    /**
     * POST /api/resume/v1/templates/preview
     * Compiles and renders a live visual preview from custom draft layout & styles.
     */
    @PostMapping("/templates/preview")
    @Operation(summary = "Preview draft template", description = "Renders mockup profile data using the provided draft layout and styles.")
    public ResponseEntity<String> previewTemplate(@RequestBody ResumeTemplateResponse request) {
        // Construct a dummy mockup profile for the editor preview
        com.resumeservice.resume.dto.client.UserProfileDto mockProfile = com.resumeservice.resume.dto.client.UserProfileDto.builder()
                .displayName("Alex Morgan")
                .headline("Lead Software Architect | Ex-Google | Distributed Systems Specialist")
                .phone("+1 (555) 019-2834")
                .city("San Francisco")
                .state("CA")
                .country("United States")
                .linkedinUrl("https://linkedin.com/in/alexmorgan")
                .githubUrl("https://github.com/alexmorgan")
                .portfolioUrl("https://alexmorgan.dev")
                .summary("Highly motivated and experienced technical leader specializing in cloud architectures, highly scalable microservices, and modern frontend platforms. Proven track record of spearheading developer productivity and engineering excellence.")
                .build();

        // Construct standard ResumeContent matching user formats
        ResumeContent content = new ResumeContent();
        content.setSummary(mockProfile.getSummary());

        // Setup mock experience matching exact ResumeExperience model
        com.resumeservice.resume.model.ResumeExperience exp1 = com.resumeservice.resume.model.ResumeExperience.builder()
                .company("Global Tech Solutions")
                .role("Senior Staff Engineer")
                .overview("Designed and implemented high-throughput processing pipeline handling 100K+ requests/sec using Kafka and Go. Mentored and guided 15+ software engineers across three cross-functional feature squads. Reduced AWS infrastructure expenditure by 35% through container scaling optimizations.")
                .selectedHighlights(List.of(
                    "Designed and implemented high-throughput processing pipeline handling 100K+ requests/sec using Kafka and Go.",
                    "Mentored and guided 15+ software engineers across three cross-functional feature squads.",
                    "Reduced AWS infrastructure expenditure by 35% through container scaling optimizations."
                ))
                .build();

        com.resumeservice.resume.model.ResumeExperience exp2 = com.resumeservice.resume.model.ResumeExperience.builder()
                .company("Startup Pioneers")
                .role("Software Engineer III")
                .overview("Re-architected monolithic web codebase to React and Next.js, boosting SEO performance by 50%. Co-authored proprietary real-time collaborative editor using WebSocket synchronization protocol.")
                .selectedHighlights(List.of(
                    "Re-architected monolithic web codebase to React and Next.js, boosting SEO performance by 50%.",
                    "Co-authored proprietary real-time collaborative editor using WebSocket synchronization protocol."
                ))
                .build();
        content.setExperience(List.of(exp1, exp2));

        // Setup mock education matching exact ResumeEducation model
        com.resumeservice.resume.model.ResumeEducation edu = com.resumeservice.resume.model.ResumeEducation.builder()
                .institution("University of California, Berkeley")
                .degree("B.S.")
                .fieldOfStudy("Computer Science")
                .cgpa(3.92)
                .startDate(java.time.LocalDate.of(2015, 9, 1))
                .endDate(java.time.LocalDate.of(2019, 5, 30))
                .build();
        content.setEducation(List.of(edu));

        // Setup mock projects matching exact ResumeProject model
        com.resumeservice.resume.model.ResumeProject proj = com.resumeservice.resume.model.ResumeProject.builder()
                .title("CloudVault Orchestrator")
                .overview("An open-source distributed secrets management and dynamic credential injection agent built on top of HashiCorp Vault.")
                .selectedHighlights(List.of(
                    "Successfully earned 2,500+ stars on GitHub and was featured in Hacker News top developer projects.",
                    "Integrated secure cryptographic modules supporting hardware security modules (HSM) compliance."
                ))
                .build();
        content.setProjects(List.of(proj));

        // Setup mock skills matching exact ResumeSkill model (individual entries category + name)
        List<com.resumeservice.resume.model.ResumeSkill> skillsList = List.of(
                com.resumeservice.resume.model.ResumeSkill.builder().category("Languages & Frameworks").name("Java").build(),
                com.resumeservice.resume.model.ResumeSkill.builder().category("Languages & Frameworks").name("Go").build(),
                com.resumeservice.resume.model.ResumeSkill.builder().category("Languages & Frameworks").name("TypeScript").build(),
                com.resumeservice.resume.model.ResumeSkill.builder().category("Languages & Frameworks").name("React").build(),
                com.resumeservice.resume.model.ResumeSkill.builder().category("Languages & Frameworks").name("Spring Boot").build(),
                com.resumeservice.resume.model.ResumeSkill.builder().category("Cloud & DevOps").name("AWS").build(),
                com.resumeservice.resume.model.ResumeSkill.builder().category("Cloud & DevOps").name("Kubernetes").build(),
                com.resumeservice.resume.model.ResumeSkill.builder().category("Cloud & DevOps").name("Docker").build(),
                com.resumeservice.resume.model.ResumeSkill.builder().category("Cloud & DevOps").name("Terraform").build()
        );
        content.setSkills(skillsList);

        // Setup achievements matching exact ResumeAchievement model
        com.resumeservice.resume.model.ResumeAchievement ach = com.resumeservice.resume.model.ResumeAchievement.builder()
                .title("1st Place Winner")
                .issuer("CalHacks Hackathon")
                .description("Won first place out of 250+ competing teams for building a decentralized peer-to-peer file sharing protocol.")
                .date(java.time.LocalDate.of(2018, 10, 15))
                .build();
        content.setAchievements(List.of(ach));

        // Setup certifications matching exact ResumeCertification model
        com.resumeservice.resume.model.ResumeCertification cert = com.resumeservice.resume.model.ResumeCertification.builder()
                .name("AWS Certified Solutions Architect – Professional")
                .issuer("Amazon Web Services")
                .issueDate(java.time.LocalDate.of(2023, 4, 15))
                .build();
        content.setCertifications(List.of(cert));

        // Render using HtmlRenderer
        Template template = Template.builder()
                .metadata(TemplateMetadata.builder()
                        .id(request.getId() != null ? request.getId().toString() : UUID.randomUUID().toString())
                        .name(request.getName() != null ? request.getName() : "Draft Preview")
                        .active(true)
                        .build())
                .htmlTemplate(request.getHtmlTemplate())
                .cssStyles(request.getCssStyles())
                .schemaJson(request.getSchemaJson())
                .build();

        String html = htmlRenderer.render(content, mockProfile, template, "alex.morgan@example.com");

        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(html);
    }
}
