package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.DeveloperCreateRequest;
import com.devconnect.DevConnect.dto.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.DeveloperPutRequest;
import com.devconnect.DevConnect.dto.DeveloperResponse;
import com.devconnect.DevConnect.dto.ProjectResponse;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService developerService;
    private final ProjectService projectService;

    public DeveloperController(DeveloperService developerService, ProjectService projectService) {
        this.developerService = developerService;
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<List<DeveloperResponse>> getAllDevelopers() {
        List<DeveloperResponse> allDevelopers = developerService.getAllDevelopers();
        if (allDevelopers == null || allDevelopers.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(allDevelopers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponse> getDeveloperByID(@PathVariable Long id) {
        DeveloperResponse developer = developerService.getDeveloperByID(id);
        if (developer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(developer);
    }

    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponse>> getDevelopersBySkill(@RequestParam String skill) {
        List<DeveloperResponse> developersWithSkill = developerService.getDevelopersBySkill(skill);
        if (developersWithSkill == null || developersWithSkill.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(developersWithSkill);
    }

    @GetMapping("/{id}/projects")
    public ResponseEntity<List<ProjectResponse>> getProjectsByDeveloperId(@PathVariable Long id) {
        List<ProjectResponse> projects = projectService.getProjectsByDeveloperId(id);
        if (projects == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        if (projects.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(projects);
    }

    @PostMapping
    public ResponseEntity<DeveloperResponse> addDeveloper(@RequestBody DeveloperCreateRequest request) {
        DeveloperResponse newDeveloper = developerService.addDeveloper(request);
        if (newDeveloper == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(newDeveloper);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponse> replaceDeveloper(@PathVariable Long id,
                                                            @RequestBody DeveloperPutRequest request) {
        DeveloperResponse updatedDeveloper = developerService.replaceDeveloper(id, request);
        if (updatedDeveloper == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(updatedDeveloper);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponse> updateDeveloper(@PathVariable Long id,
                                                           @RequestBody DeveloperPatchRequest request) {
        DeveloperResponse updatedDeveloper = developerService.updateDeveloper(id, request);
        if (updatedDeveloper == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(updatedDeveloper);
    }
}
