package com.profileservice.profile.service;

import com.profileservice.profile.dto.request.CreateProjectRequest;
import com.profileservice.profile.dto.request.UpdateProjectRequest;
import com.profileservice.profile.dto.response.ProjectResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for project operations.
 */
public interface ProjectService {

    /**
     * Returns all projects for the authenticated user,
     * ordered by pinned first, then updatedAt descending.
     *
     * @return list of project responses
     */
    List<ProjectResponse> getAllProjects();

    /**
     * Returns a complete project with highlights and skills.
     *
     * @param id the project ID
     * @return the project detail response
     */
    ProjectResponse getProjectById(UUID id);

    /**
     * Creates a new project for the authenticated user.
     *
     * @param request the create project request
     * @return the created project response
     */
    ProjectResponse createProject(CreateProjectRequest request);

    /**
     * Partially updates a project owned by the authenticated user.
     *
     * @param id      the project ID
     * @param request the update request with optional fields
     * @return the updated project response
     */
    ProjectResponse updateProject(UUID id, UpdateProjectRequest request);

    /**
     * Deletes a project and all its highlights and skills.
     *
     * @param id the project ID
     */
    void deleteProject(UUID id);
}
