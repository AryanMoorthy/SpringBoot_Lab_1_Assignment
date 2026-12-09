package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.DeveloperSummaryDto;
import com.devconnect.DevConnect.dto.ProjectCreateRequest;
import com.devconnect.DevConnect.dto.ProjectPatchRequest;
import com.devconnect.DevConnect.dto.ProjectPutRequest;
import com.devconnect.DevConnect.dto.ProjectResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        return projectRepository.findById(projectId)
                .map(this::toResponse)
                .orElse(null);
    }

    @Override
    public ProjectResponse createProject(ProjectCreateRequest request) {
        if (request.getOwnerId() == null) {
            return null;
        }
        Optional<Developer> ownerOpt = developerRepository.findById(request.getOwnerId());
        if (ownerOpt.isEmpty()) {
            return null;
        }

        Project project = new Project();
        project.setTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setStatus(request.getStatus());
        project.setOwner(ownerOpt.get());

        Project saved = projectRepository.save(project);
        return toResponse(saved);
    }

    @Override
    public ProjectResponse replaceProject(Long projectId, ProjectPutRequest request) {
        Optional<Project> existingOpt = projectRepository.findById(projectId);
        if (existingOpt.isEmpty() || request.getOwnerId() == null) {
            return null;
        }

        Optional<Developer> ownerOpt = developerRepository.findById(request.getOwnerId());
        if (ownerOpt.isEmpty()) {
            return null;
        }

        Project existing = existingOpt.get();
        existing.setTitle(request.getTitle());
        existing.setDescription(request.getDescription());
        existing.setStatus(request.getStatus());
        existing.setOwner(ownerOpt.get());

        Project saved = projectRepository.save(existing);
        return toResponse(saved);
    }

    @Override
    public ProjectResponse updateProject(Long projectId, ProjectPatchRequest request) {
        Optional<Project> existingOpt = projectRepository.findById(projectId);
        if (existingOpt.isEmpty()) {
            return null;
        }

        Project existing = existingOpt.get();
        if (request.getTitle() != null) {
            existing.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            existing.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            existing.setStatus(request.getStatus());
        }
        if (request.getOwnerId() != null) {
            Optional<Developer> ownerOpt = developerRepository.findById(request.getOwnerId());
            if (ownerOpt.isEmpty()) {
                return null;
            }
            existing.setOwner(ownerOpt.get());
        }

        Project saved = projectRepository.save(existing);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        return projectRepository.findProjectsBySkill(skill).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            return null;
        }
        return projectRepository.findByOwnerDeveloperId(developerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setTitle(project.getTitle());
        response.setDescription(project.getDescription());
        response.setStatus(project.getStatus());
        response.setCreatedAt(project.getCreatedAt());
        response.setUpdatedAt(project.getUpdatedAt());

        if (project.getOwner() != null) {
            Developer owner = project.getOwner();
            response.setOwner(new DeveloperSummaryDto(
                    owner.getDeveloperId(),
                    owner.getName(),
                    owner.getEmail()
            ));
        }

        return response;
    }
}
