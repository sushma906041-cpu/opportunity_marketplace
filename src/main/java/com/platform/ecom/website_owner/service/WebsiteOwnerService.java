package com.platform.ecom.website_owner.service;

import com.platform.ecom.website_owner.dto.RegisterWebsiteOwnerRequest;
import com.platform.ecom.website_owner.dto.UpdateWebsiteOwnerRequest;
import com.platform.ecom.website_owner.dto.UpdateWebsiteOwnerStatusRequest;
import com.platform.ecom.website_owner.dto.WebsiteOwnerResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface WebsiteOwnerService {

    WebsiteOwnerResponse registerOwner(
            RegisterWebsiteOwnerRequest request
    );

    List<WebsiteOwnerResponse> getAllOwners();

    WebsiteOwnerResponse getOwnerById(Long id);

    WebsiteOwnerResponse getOwnerByEmail(String email);

    WebsiteOwnerResponse updateOwner(
            Long id,
            UpdateWebsiteOwnerRequest request
    );

    WebsiteOwnerResponse updateOwnerStatus(
            Long id,
            UpdateWebsiteOwnerStatusRequest request
    );

    void deactivateOwner(Long id);
}
