package com.resumeservice.resume.merger;

import com.resumeservice.resume.model.ResumeContent;
import com.resumeservice.resume.model.ResumeExperience;
import com.resumeservice.resume.model.ResumeProject;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

/**
 * Utility responsible for merging section-specific optimizations into the main ResumeContent structure.
 */
@Component
public class ResumeContentMerger {

    /**
     * Merges optimized summary details into the current ResumeContent.
     *
     * @param current   the current content
     * @param optimized the optimized content wrapper
     * @return the merged content
     */
    public ResumeContent mergeSummary(ResumeContent current, ResumeContent optimized) {
        if (optimized != null && optimized.getSummary() != null) {
            current.setSummary(optimized.getSummary());
        }
        return current;
    }

    /**
     * Merges an optimized project record into the current ResumeContent projects list.
     *
     * @param current          the current content
     * @param optimizedProject the optimized project details
     * @param index            the target list index
     * @return the merged content
     */
    public ResumeContent mergeProject(ResumeContent current, ResumeProject optimizedProject, int index) {
        if (current.getProjects() == null) {
            current.setProjects(new ArrayList<>());
        }

        if (index >= 0 && index < current.getProjects().size()) {
            current.getProjects().set(index, optimizedProject);
        } else {
            // Append as fallback
            current.getProjects().add(optimizedProject);
        }
        return current;
    }

    /**
     * Merges an optimized experience record into the current ResumeContent experience list.
     *
     * @param current             the current content
     * @param optimizedExperience the optimized experience details
     * @param index               the target list index
     * @return the merged content
     */
    public ResumeContent mergeExperience(ResumeContent current, ResumeExperience optimizedExperience, int index) {
        if (current.getExperience() == null) {
            current.setExperience(new ArrayList<>());
        }

        if (index >= 0 && index < current.getExperience().size()) {
            current.getExperience().set(index, optimizedExperience);
        } else {
            // Append as fallback
            current.getExperience().add(optimizedExperience);
        }
        return current;
    }
}
