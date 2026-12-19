package com.resumeservice.resume.renderer;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeservice.resume.dto.client.UserProfileDto;
import com.resumeservice.resume.exception.RenderingException;
import com.resumeservice.resume.model.*;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * HtmlRenderer compiles a Resume + Profile + Template into static HTML.
 *
 * <h3>Placeholder contract</h3>
 * <p>The following tokens are recognised inside {@code layout.html}:</p>
 *
 * <h4>Header / profile tokens (plain string interpolation)</h4>
 * <ul>
 *   <li>{@code {{displayName}}}   — candidate full name</li>
 *   <li>{@code {{headline}}}      — professional headline / role</li>
 *   <li>{@code {{contactDetails}}}— pipe-joined contact bar (email · phone · location)</li>
 *   <li>{@code {{socialLinks}}}   — anchor tags for LinkedIn / GitHub / Portfolio</li>
 *   <li>{@code {{email}}}, {{phone}}, {{city}}, {{state}}, {{country}},
 *       {{linkedin}}, {{github}}, {{portfolio}}} — individual raw values</li>
 *   <li>{@code {{CSS_STYLES}}}    — inline CSS content</li>
 * </ul>
 *
 * <h4>Section tokens</h4>
 * <ul>
 *   <li>{@code {{SECTIONS}}} — <strong>legacy aggregate</strong>. Emits every
 *       supported section as a complete {@code <section class="section"><h2>…</h2>…</section>}
 *       block, in the order defined by the template schema.</li>
 *   <li>{@code {{summary}}}, {{experience}}, {{education}}, {{projects}},
 *       {{skills}}, {{achievements}}, {{certifications}}
 *       — <strong>individual section bodies</strong>. Emit ONLY the entry
 *       content (no {@code <section>} wrapper, no {@code <h2>} title).
 *       This lets the template author write their own section chrome, e.g.
 *
 *       <pre>{@code
 *         <section class="my-exp">
 *           <h2>Work</h2>
 *           {{experience}}
 *         </section>
 *       }</pre>
 *   </li>
 * </ul>
 *
 * <p><strong>Do not mix {@code {{SECTIONS}}} with individual section tokens</strong>
 * — you will get duplicate content.</p>
 *
 * <h4>Emitted CSS classes (style these in {@code style.css})</h4>
 * <ul>
 *   <li>{@code .entry}                 — wrapper around each entry</li>
 *   <li>{@code .entry__header}         — flex row: title left, date right</li>
 *   <li>{@code .entry__title}          — bold entry title</li>
 *   <li>{@code .entry__date}           — date range, right-aligned</li>
 *   <li>{@code .entry__meta}           — secondary line (company, institution, etc.)</li>
 *   <li>{@code .entry__overview}       — optional overview paragraph</li>
 *   <li>{@code .entry__bullets}        — {@code <ul>} of highlights</li>
 *   <li>{@code .entry__bullet}         — {@code <li>} single highlight</li>
 *   <li>{@code .skills-grid}           — wrapper for skill categories</li>
 *   <li>{@code .skill-category}        — one row per skill category</li>
 *   <li>{@code .skill-category__name}  — category label</li>
 *   <li>{@code .skill-tag}             — individual skill pill</li>
 * </ul>
 */
@Component
public class HtmlRenderer {

    private static final Logger log = LoggerFactory.getLogger(HtmlRenderer.class);
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    private static final List<String> DEFAULT_SECTION_ORDER = List.of(
            "summary", "experience", "education", "projects",
            "skills", "achievements", "certifications"
    );

    // Sections that support both a legacy full-block render (with <section><h2>)
    // AND a body-only render (individual placeholder).
    private static final Set<String> INDIVIDUAL_SECTION_TOKENS = Set.of(
            "summary", "experience", "education", "projects",
            "skills", "achievements", "certifications"
    );

    private final ObjectMapper objectMapper;

    public HtmlRenderer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Public entry point
    // ─────────────────────────────────────────────────────────────────────────

    public String render(ResumeContent content,
                         UserProfileDto profile,
                         Template template,
                         String userEmail) {
        log.info("Rendering Started for template ID: {}", template.getMetadata().getId());

        try {
            TemplateSchema schema = parseSchemaSafely(template.getSchemaJson());
            List<String> sectionOrder = resolveSectionOrder(schema);
            List<String> supportedSections = resolveSupportedSections(schema, sectionOrder);
            TemplateSchema.Limits limits =
                    schema.getLimits() != null ? schema.getLimits() : new TemplateSchema.Limits();

            // Null-safety wrapper so downstream helpers never NPE
            ResumeContent safeContent = content != null ? content : new ResumeContent();

            // 1. Pre-render header/profile values
            HeaderData header = buildHeaderData(profile, userEmail);

            // 2. Pre-render each section body (used by BOTH the aggregate SECTIONS
            //    placeholder and by individual placeholders).
            Map<String, String> sectionBodies      = new LinkedHashMap<>();
            Map<String, String> sectionFullBlocks  = new LinkedHashMap<>();

            for (String key : sectionOrder) {
                if (!supportedSections.contains(key)) continue;
                String normalizedKey = key.toLowerCase(Locale.ROOT);

                String body  = renderSectionBody(normalizedKey, safeContent, limits);
                String title = sectionTitle(normalizedKey);

                sectionBodies.put(normalizedKey, body);

                // Full block only emitted if the body has content
                if (!body.isBlank()) {
                    sectionFullBlocks.put(
                            normalizedKey,
                            "<section class=\"section\">\n" +
                            "  <h2 class=\"section-title\">" + escapeHtml(title) + "</h2>\n" +
                            body +
                            "</section>\n"
                    );
                }
            }

            // 3. Assemble the aggregate {{SECTIONS}} output in schema order
            StringBuilder allSections = new StringBuilder();
            for (String key : sectionOrder) {
                String block = sectionFullBlocks.get(key.toLowerCase(Locale.ROOT));
                if (block != null) allSections.append(block);
            }

            // 4. Interpolate template — the single-pass token replacer handles
            //    everything so nothing is left as literal {{token}}.
            Map<String, String> tokens = new HashMap<>();
            // Header + profile tokens
            tokens.put("displayName",    header.displayName);
            tokens.put("headline",       header.headline);
            tokens.put("contactDetails", header.contactDetails);
            tokens.put("socialLinks",    header.socialLinks);
            tokens.put("email",          nullSafe(userEmail));
            tokens.put("phone",          nullSafe(profile.getPhone()));
            tokens.put("city",           nullSafe(profile.getCity()));
            tokens.put("state",          nullSafe(profile.getState()));
            tokens.put("country",        nullSafe(profile.getCountry()));
            tokens.put("linkedin",       nullSafe(profile.getLinkedinUrl()));
            tokens.put("github",         nullSafe(profile.getGithubUrl()));
            tokens.put("portfolio",      nullSafe(profile.getPortfolioUrl()));
            // Styles + aggregate sections
            tokens.put("CSS_STYLES",     nullSafe(template.getCssStyles()));
            tokens.put("SECTIONS",       allSections.toString());
            // Individual section body tokens
            for (String key : INDIVIDUAL_SECTION_TOKENS) {
                tokens.put(key, sectionBodies.getOrDefault(key, ""));
            }

            String finalHtml = interpolate(template.getHtmlTemplate(), tokens);

            log.info("Rendering Finished for template ID: {}", template.getMetadata().getId());
            return finalHtml;

        } catch (Exception ex) {
            log.error("Failed compiling template HTML", ex);
            throw new RenderingException("Failed converting resume content to HTML representation.", ex);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Token interpolation — single-pass, case-sensitive, handles unknown tokens
    // by resolving them to empty string so raw {{tokens}} never leak into
    // the final HTML.
    // ─────────────────────────────────────────────────────────────────────────

    private static final Pattern TOKEN_PATTERN = 
    Pattern.compile("\\{\\s*\\{\\s*([A-Za-z_][A-Za-z0-9_]*)\\s*\\}\\s*\\}");

    private String interpolate(String template, Map<String, String> tokens) {
        if (template == null || template.isEmpty()) return "";

        Matcher matcher = TOKEN_PATTERN.matcher(template);
        StringBuilder sb = new StringBuilder(template.length());

        while (matcher.find()) {
            String key = matcher.group(1);
            String value;

            // Exact match first (preserves case for tokens like CSS_STYLES / SECTIONS)
            if (tokens.containsKey(key)) {
                value = tokens.get(key);
            } else {
                // Fallback: case-insensitive lookup for lenient matching
                String lowerKey = key.toLowerCase(Locale.ROOT);
                if (tokens.containsKey(lowerKey)) {
                    value = tokens.get(lowerKey);
                } else {
                    // Unknown token — replace with empty string so we never
                    // leak {{foo}} into the final output. Log at debug level
                    // so template authors can see which tokens are undefined.
                    log.debug("Unresolved template token: {{{}}}", key);
                    value = "";
                }
            }

            matcher.appendReplacement(sb, Matcher.quoteReplacement(value != null ? value : ""));
        }
        matcher.appendTail(sb);

        return sb.toString();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Schema helpers
    // ─────────────────────────────────────────────────────────────────────────

    private TemplateSchema parseSchemaSafely(String schemaJson) {
        if (schemaJson == null || schemaJson.trim().isEmpty() || "{}".equals(schemaJson.trim())) {
            return new TemplateSchema();
        }
        try {
            TemplateSchema parsed = objectMapper.readValue(schemaJson, TemplateSchema.class);
            return parsed != null ? parsed : new TemplateSchema();
        } catch (Exception e) {
            log.warn("Invalid schemaJson: {}. Falling back to defaults.", e.getMessage());
            return new TemplateSchema();
        }
    }

    private List<String> resolveSectionOrder(TemplateSchema schema) {
        List<String> order = schema.getSectionOrder();
        return (order == null || order.isEmpty()) ? DEFAULT_SECTION_ORDER : order;
    }

    private List<String> resolveSupportedSections(TemplateSchema schema, List<String> sectionOrder) {
        List<String> supported = schema.getSupportedSections();
        return (supported == null || supported.isEmpty()) ? sectionOrder : supported;
    }

    private String sectionTitle(String key) {
        switch (key) {
            case "summary":        return "Professional Summary";
            case "experience":     return "Work Experience";
            case "education":      return "Education";
            case "projects":       return "Projects";
            case "skills":         return "Skills";
            case "achievements":   return "Achievements";
            case "certifications": return "Certifications";
            default:               return capitalize(key);
        }
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return "";
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Header builder
    // ─────────────────────────────────────────────────────────────────────────

    private static final class HeaderData {
        final String displayName;
        final String headline;
        final String contactDetails;
        final String socialLinks;

        HeaderData(String displayName, String headline, String contactDetails, String socialLinks) {
            this.displayName    = displayName;
            this.headline       = headline;
            this.contactDetails = contactDetails;
            this.socialLinks    = socialLinks;
        }
    }

    private HeaderData buildHeaderData(UserProfileDto profile, String userEmail) {
        String displayName = nullSafe(profile.getDisplayName());
        String headline    = nullSafe(profile.getHeadline());

        List<String> contactParts = new ArrayList<>();
        if (userEmail != null && !userEmail.isBlank())              contactParts.add(userEmail);
        if (profile.getPhone() != null && !profile.getPhone().isBlank()) contactParts.add(profile.getPhone());

        List<String> locationParts = new ArrayList<>();
        if (profile.getCity()    != null && !profile.getCity().isBlank())    locationParts.add(profile.getCity());
        if (profile.getState()   != null && !profile.getState().isBlank())   locationParts.add(profile.getState());
        if (profile.getCountry() != null && !profile.getCountry().isBlank()) locationParts.add(profile.getCountry());
        if (!locationParts.isEmpty()) contactParts.add(String.join(", ", locationParts));

        String contactDetails = String.join(" | ", contactParts);

        List<String> socialParts = new ArrayList<>();
        if (profile.getLinkedinUrl() != null && !profile.getLinkedinUrl().isBlank())
            socialParts.add("<a href=\"" + escapeAttr(profile.getLinkedinUrl()) + "\" target=\"_blank\" rel=\"noopener\">LinkedIn</a>");
        if (profile.getGithubUrl() != null && !profile.getGithubUrl().isBlank())
            socialParts.add("<a href=\"" + escapeAttr(profile.getGithubUrl()) + "\" target=\"_blank\" rel=\"noopener\">GitHub</a>");
        if (profile.getPortfolioUrl() != null && !profile.getPortfolioUrl().isBlank())
            socialParts.add("<a href=\"" + escapeAttr(profile.getPortfolioUrl()) + "\" target=\"_blank\" rel=\"noopener\">Portfolio</a>");
        String socialLinks = String.join(" | ", socialParts);

        return new HeaderData(displayName, headline, contactDetails, socialLinks);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Section body dispatcher — returns ONLY the entries, no wrapper/title.
    // ─────────────────────────────────────────────────────────────────────────

    private String renderSectionBody(String key, ResumeContent content, TemplateSchema.Limits limits) {
        StringBuilder sb = new StringBuilder();
        switch (key) {
            case "summary":        renderSummaryBody(sb, content.getSummary());                          break;
            case "experience":     renderExperienceBody(sb, content.getExperience(), limits);            break;
            case "education":      renderEducationBody(sb, content.getEducation());                      break;
            case "projects":       renderProjectsBody(sb, content.getProjects(), limits);                break;
            case "skills":         renderSkillsBody(sb, content.getSkills(), limits);                    break;
            case "achievements":   renderAchievementsBody(sb, content.getAchievements());                break;
            case "certifications": renderCertificationsBody(sb, content.getCertifications());            break;
            default:
                log.debug("Unknown section key '{}' — skipping.", key);
        }
        return sb.toString();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Section bodies
    // Each helper writes ONLY the inner content. The caller decides whether
    // to wrap it in a <section><h2>...</h2>...</section> block.
    // ─────────────────────────────────────────────────────────────────────────

    private void renderSummaryBody(StringBuilder sb, String summary) {
        if (summary == null || summary.isBlank()) return;
        sb.append("  <p class=\"summary-text\">").append(escapeHtml(summary)).append("</p>\n");
    }

    private void renderExperienceBody(StringBuilder sb, List<ResumeExperience> list, TemplateSchema.Limits limits) {
        if (list == null || list.isEmpty()) return;

        int maxItems = limits.getMaxExperience() > 0 ? limits.getMaxExperience() : Integer.MAX_VALUE;
        int count = 0;

        for (ResumeExperience exp : list) {
            if (count >= maxItems) break;

            sb.append("  <div class=\"entry\">\n")
              .append("    <div class=\"entry__header\">\n")
              .append("      <span class=\"entry__title\">")
              .append(escapeHtml(nullSafe(exp.getRole())))
              .append(" at ")
              .append(escapeHtml(nullSafe(exp.getCompany())))
              .append("</span>\n")
              .append("    </div>\n");

            if (exp.getOverview() != null && !exp.getOverview().isBlank()) {
                sb.append("    <p class=\"entry__overview\">").append(escapeHtml(exp.getOverview())).append("</p>\n");
            }

            appendHighlights(sb, exp.getSelectedHighlights(), limits.getMaxHighlights());

            sb.append("  </div>\n");
            count++;
        }
    }

    private void renderEducationBody(StringBuilder sb, List<ResumeEducation> list) {
        if (list == null || list.isEmpty()) return;

        for (ResumeEducation edu : list) {
            sb.append("  <div class=\"entry\">\n")
              .append("    <div class=\"entry__header\">\n")
              .append("      <span class=\"entry__title\">")
              .append(escapeHtml(nullSafe(edu.getDegree())))
              .append(" in ")
              .append(escapeHtml(nullSafe(edu.getFieldOfStudy())))
              .append("</span>\n")
              .append("      <span class=\"entry__date\">")
              .append(formatDateRange(edu.getStartDate(), edu.getEndDate()))
              .append("</span>\n")
              .append("    </div>\n")
              .append("    <div class=\"entry__meta\">\n")
              .append("      <span>").append(escapeHtml(nullSafe(edu.getInstitution()))).append("</span>\n");

            if (edu.getCgpa() != null) {
                sb.append("      <span>CGPA: ").append(edu.getCgpa()).append("</span>\n");
            }
            sb.append("    </div>\n")
              .append("  </div>\n");
        }
    }

    private void renderProjectsBody(StringBuilder sb, List<ResumeProject> list, TemplateSchema.Limits limits) {
        if (list == null || list.isEmpty()) return;

        int maxItems = limits.getMaxProjects() > 0 ? limits.getMaxProjects() : Integer.MAX_VALUE;
        int count = 0;

        for (ResumeProject proj : list) {
            if (count >= maxItems) break;

            sb.append("  <div class=\"entry\">\n")
              .append("    <div class=\"entry__header\">\n")
              .append("      <span class=\"entry__title\">")
              .append(escapeHtml(nullSafe(proj.getTitle())))
              .append("</span>\n")
              .append("    </div>\n");

            if (proj.getOverview() != null && !proj.getOverview().isBlank()) {
                sb.append("    <p class=\"entry__overview\">").append(escapeHtml(proj.getOverview())).append("</p>\n");
            }

            appendHighlights(sb, proj.getSelectedHighlights(), limits.getMaxHighlights());

            sb.append("  </div>\n");
            count++;
        }
    }

    private void renderSkillsBody(StringBuilder sb, List<ResumeSkill> list, TemplateSchema.Limits limits) {
        if (list == null || list.isEmpty()) return;

        Map<String, List<ResumeSkill>> grouped = list.stream()
                .filter(s -> s.getName() != null && !s.getName().isBlank())
                .collect(Collectors.groupingBy(
                        s -> (s.getCategory() != null && !s.getCategory().isBlank()) ? s.getCategory() : "Other",
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        if (grouped.isEmpty()) return;

        int maxSkills = limits.getMaxSkills() > 0 ? limits.getMaxSkills() : Integer.MAX_VALUE;
        int totalRendered = 0;

        sb.append("  <div class=\"skills-grid\">\n");
        for (Map.Entry<String, List<ResumeSkill>> entry : grouped.entrySet()) {
            if (totalRendered >= maxSkills) break;

            List<String> pills = new ArrayList<>();
            for (ResumeSkill s : entry.getValue()) {
                if (totalRendered >= maxSkills) break;
                pills.add("<span class=\"skill-tag\">" + escapeHtml(s.getName()) + "</span>");
                totalRendered++;
            }
            if (pills.isEmpty()) continue;

            sb.append("    <div class=\"skill-category\">\n")
              .append("      <span class=\"skill-category__name\">").append(escapeHtml(entry.getKey())).append("</span>\n")
              .append("      ").append(String.join(" ", pills)).append("\n")
              .append("    </div>\n");
        }
        sb.append("  </div>\n");
    }

    private void renderAchievementsBody(StringBuilder sb, List<ResumeAchievement> list) {
        if (list == null || list.isEmpty()) return;

        for (ResumeAchievement ach : list) {
            sb.append("  <div class=\"entry\">\n")
              .append("    <div class=\"entry__header\">\n")
              .append("      <span class=\"entry__title\">").append(escapeHtml(nullSafe(ach.getTitle()))).append("</span>\n")
              .append("      <span class=\"entry__date\">").append(formatDate(ach.getDate())).append("</span>\n")
              .append("    </div>\n");

            if (ach.getIssuer() != null && !ach.getIssuer().isBlank()) {
                sb.append("    <div class=\"entry__meta\">\n")
                  .append("      <span>").append(escapeHtml(ach.getIssuer())).append("</span>\n")
                  .append("    </div>\n");
            }

            if (ach.getDescription() != null && !ach.getDescription().isBlank()) {
                sb.append("    <p class=\"entry__overview\">").append(escapeHtml(ach.getDescription())).append("</p>\n");
            }

            sb.append("  </div>\n");
        }
    }

    private void renderCertificationsBody(StringBuilder sb, List<ResumeCertification> list) {
        if (list == null || list.isEmpty()) return;

        for (ResumeCertification cert : list) {
            sb.append("  <div class=\"entry\">\n")
              .append("    <div class=\"entry__header\">\n")
              .append("      <span class=\"entry__title\">").append(escapeHtml(nullSafe(cert.getName()))).append("</span>\n")
              .append("      <span class=\"entry__date\">")
              .append(formatDateRange(cert.getIssueDate(), cert.getExpiryDate()))
              .append("</span>\n")
              .append("    </div>\n")
              .append("    <div class=\"entry__meta\">\n")
              .append("      <span>").append(escapeHtml(nullSafe(cert.getIssuer()))).append("</span>\n");

            if (cert.getCredentialId() != null && !cert.getCredentialId().isBlank()) {
                sb.append("      <span>ID: ").append(escapeHtml(cert.getCredentialId())).append("</span>\n");
            }
            sb.append("    </div>\n");

            if (cert.getCredentialUrl() != null && !cert.getCredentialUrl().isBlank()) {
                sb.append("    <a class=\"entry__link\" href=\"").append(escapeAttr(cert.getCredentialUrl()))
                  .append("\" target=\"_blank\" rel=\"noopener\">View Credential</a>\n");
            }

            sb.append("  </div>\n");
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Small helpers
    // ─────────────────────────────────────────────────────────────────────────

    private void appendHighlights(StringBuilder sb, List<String> highlights, int limitFromSchema) {
        if (highlights == null || highlights.isEmpty()) return;
        int max = limitFromSchema > 0 ? limitFromSchema : Integer.MAX_VALUE;
        int i = 0;
        sb.append("    <ul class=\"entry__bullets\">\n");
        for (String bullet : highlights) {
            if (i >= max) break;
            sb.append("      <li class=\"entry__bullet\">").append(escapeHtml(bullet)).append("</li>\n");
            i++;
        }
        sb.append("    </ul>\n");
    }

    private String nullSafe(String s) { return s == null ? "" : s; }

    private String formatDate(LocalDate date) {
        return date == null ? "" : date.format(DATE_FORMATTER);
    }

    private String formatDateRange(LocalDate start, LocalDate end) {
        String startStr = start != null ? start.format(DATE_FORMATTER) : "Start";
        String endStr   = end   != null ? end.format(DATE_FORMATTER)   : "Present";
        return startStr + " - " + endStr;
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }

    // For href/src attribute values — keep it minimal so URLs stay usable.
    private String escapeAttr(String text) {
        if (text == null) return "";
        return text.replace("\"", "&quot;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Schema DTO
    // ─────────────────────────────────────────────────────────────────────────

    @Data
    private static class TemplateSchema {
        @JsonProperty("supportedSections") private List<String> supportedSections;
        @JsonProperty("sectionOrder")      private List<String> sectionOrder;
        @JsonProperty("limits")            private Limits limits;

        @Data
        public static class Limits {
            @JsonProperty("maxProjects")   private int maxProjects   = Integer.MAX_VALUE;
            @JsonProperty("maxExperience") private int maxExperience = Integer.MAX_VALUE;
            @JsonProperty("maxHighlights") private int maxHighlights = Integer.MAX_VALUE;
            @JsonProperty("maxSkills")     private int maxSkills     = Integer.MAX_VALUE;
        }
    }
}