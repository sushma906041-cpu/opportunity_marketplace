package com.platform.ecom.website_developer.service;

import com.platform.ecom.website_developer.dto.CreateDeveloperRequest;
import com.platform.ecom.website_developer.dto.DeveloperResponse;
import com.platform.ecom.website_developer.dto.UpdateDeveloperRequest;
import com.platform.ecom.website_developer.dto.UpdateDeveloperStatusRequest;
import com.platform.ecom.website_developer.entity.DeveloperStatus;

import java.util.List;


public interface WebsiteDeveloperService {

    DeveloperResponse createDeveloper(CreateDeveloperRequest request);

    List<DeveloperResponse> getAllDevelopers();

    DeveloperResponse getDeveloperById(Long id);

    List<DeveloperResponse> getDevelopersByStatus(DeveloperStatus status);

    List<DeveloperResponse> getDevelopersCreatedBy(Long platformOwnerId);

    DeveloperResponse updateDeveloper(Long id, UpdateDeveloperRequest request);

    DeveloperResponse updateDeveloperStatus(
            Long id,
            UpdateDeveloperStatusRequest request
    );

    void deactivateDeveloper(Long id);
}
