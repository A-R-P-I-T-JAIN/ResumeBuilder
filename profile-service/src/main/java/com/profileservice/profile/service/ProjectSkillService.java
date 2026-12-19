package com.profileservice.profile.service;

import com.profileservice.profile.dto.request.AddProjectSkillRequest;
import com.profileservice.profile.dto.response.ProjectSkillResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for project skill operations.
 */
public interface ProjectSkillService {

    /**
     * Returns all skills attached to a project.
     *
     * @param projectId the project ID
     * @return list of project skill responses
     */
    List<ProjectSkillResponse> getSkillsByProjectId(UUID projectId);

    /**
     * Attaches a master skill to a project.
     *
     * @param projectId the project ID
     * @param request   the add skill request
     * @return the created project skill response
     */
    ProjectSkillResponse addSkillToProject(UUID projectId, AddProjectSkillRequest request);

    /**
     * Removes a skill mapping from a project.
     * Does not delete the master skill.
     *
     * @param projectId the project ID
     * @param skillId   the master skill ID
     */
    void removeSkillFromProject(UUID projectId, UUID skillId);
}
