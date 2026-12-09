package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.ProjectCreateRequest;
import com.devconnect.DevConnect.dto.ProjectPatchRequest;
import com.devconnect.DevConnect.dto.ProjectPutRequest;
import com.devconnect.DevConnect.dto.ProjectResponse;

import java.util.List;

public interface ProjectService {

    List<ProjectResponse> getAllProjects();

    ProjectResponse getProjectById(Long projectId);

    ProjectResponse createProject(ProjectCreateRequest request);

    ProjectResponse replaceProject(Long projectId, ProjectPutRequest request);

    ProjectResponse updateProject(Long projectId, ProjectPatchRequest request);

    List<ProjectResponse> getProjectsBySkill(String skill);

    List<ProjectResponse> getProjectsByDeveloperId(Long developerId);
}
