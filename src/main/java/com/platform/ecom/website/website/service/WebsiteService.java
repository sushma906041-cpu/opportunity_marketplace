package com.platform.ecom.website.website.service;

import com.platform.ecom.website.website.dto.CreateWebsiteRequest;
import com.platform.ecom.website.website.dto.TransferWebsiteOwnershipRequest;
import com.platform.ecom.website.website.dto.UpdateWebsiteRequest;
import com.platform.ecom.website.website.dto.WebsiteResponse;

import java.util.List;

public interface WebsiteService {

    WebsiteResponse createWebsite(
            CreateWebsiteRequest request,
            Long currentOwnerId,
            boolean createdByDeveloper
    );

    WebsiteResponse getWebsite(Long websiteId);

    List<WebsiteResponse> getMyWebsites(Long ownerId);

    List<WebsiteResponse> getDeveloperCreatedWebsites(Long developerId);

    WebsiteResponse updateWebsite(Long websiteId, UpdateWebsiteRequest request);

    WebsiteResponse transferOwnership(
            Long websiteId,
            TransferWebsiteOwnershipRequest request
    );

    void deleteWebsite(Long websiteId);
}
