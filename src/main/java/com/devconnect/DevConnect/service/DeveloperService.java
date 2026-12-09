package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.DeveloperCreateRequest;
import com.devconnect.DevConnect.dto.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.DeveloperPutRequest;
import com.devconnect.DevConnect.dto.DeveloperResponse;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponse> getAllDevelopers();

    DeveloperResponse getDeveloperByID(Long developerId);

    List<DeveloperResponse> getDevelopersBySkill(String skill);

    DeveloperResponse addDeveloper(DeveloperCreateRequest request);

    DeveloperResponse replaceDeveloper(Long developerId, DeveloperPutRequest request);

    DeveloperResponse updateDeveloper(Long developerId, DeveloperPatchRequest request);
}
