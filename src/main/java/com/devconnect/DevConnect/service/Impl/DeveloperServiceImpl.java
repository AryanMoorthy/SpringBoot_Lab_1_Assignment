package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.DeveloperCreateRequest;
import com.devconnect.DevConnect.dto.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.DeveloperPutRequest;
import com.devconnect.DevConnect.dto.DeveloperResponse;
import com.devconnect.DevConnect.dto.SkillSummaryDto;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperByID(Long developerId) {
        return developerRepository.findById(developerId)
                .map(this::toResponse)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDevelopersBySkill(String skill) {
        return developerRepository.findDevelopersBySkill(skill).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public DeveloperResponse addDeveloper(DeveloperCreateRequest request) {
        if (developerRepository.findByEmailOrPhoneNumber(request.getEmail(), request.getPhoneNumber()).isPresent()) {
            return null;
        }

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setLinkedInURL(request.getLinkedInURL());
        developer.setGithubInURL(request.getGithubInURL());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolveSkills(request.getSkillIds()));

        Developer saved = developerRepository.save(developer);
        return toResponse(saved);
    }

    @Override
    public DeveloperResponse replaceDeveloper(Long developerId, DeveloperPutRequest request) {
        Optional<Developer> existingOpt = developerRepository.findById(developerId);
        if (existingOpt.isEmpty()) {
            return null;
        }

        Developer existing = existingOpt.get();
        existing.setName(request.getName());
        existing.setEmail(request.getEmail());
        existing.setPhoneNumber(request.getPhoneNumber());
        existing.setBio(request.getBio());
        existing.setCity(request.getCity());
        existing.setLinkedInURL(request.getLinkedInURL());
        existing.setGithubInURL(request.getGithubInURL());
        existing.setYearsOfExperience(request.getYearsOfExperience());

        if (existing.getSkills() != null) {
            existing.getSkills().clear();
        }
        existing.setSkills(resolveSkills(request.getSkillIds()));

        Developer saved = developerRepository.save(existing);
        return toResponse(saved);
    }

    @Override
    public DeveloperResponse updateDeveloper(Long developerId, DeveloperPatchRequest request) {
        Optional<Developer> existingOpt = developerRepository.findById(developerId);
        if (existingOpt.isEmpty()) {
            return null;
        }

        Developer existing = existingOpt.get();
        if (request.getName() != null) {
            existing.setName(request.getName());
        }
        if (request.getEmail() != null) {
            existing.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null) {
            existing.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getBio() != null) {
            existing.setBio(request.getBio());
        }
        if (request.getCity() != null) {
            existing.setCity(request.getCity());
        }
        if (request.getLinkedInURL() != null) {
            existing.setLinkedInURL(request.getLinkedInURL());
        }
        if (request.getGithubInURL() != null) {
            existing.setGithubInURL(request.getGithubInURL());
        }
        if (request.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getSkillIds() != null) {
            if (existing.getSkills() != null) {
                existing.getSkills().clear();
            }
            existing.setSkills(resolveSkills(request.getSkillIds()));
        }

        Developer saved = developerRepository.save(existing);
        return toResponse(saved);
    }

    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        return skillRepository.findAllById(skillIds);
    }

    private DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.setDeveloperId(developer.getDeveloperId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setLinkedInURL(developer.getLinkedInURL());
        response.setGithubInURL(developer.getGithubInURL());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());

        List<SkillSummaryDto> skillDtos = developer.getSkills() == null
                ? Collections.emptyList()
                : developer.getSkills().stream()
                .map(s -> new SkillSummaryDto(s.getSkillId(), s.getName(), s.getCategory()))
                .toList();
        response.setSkills(skillDtos);

        return response;
    }
}
