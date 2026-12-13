package com.platform.ecom.website.website_api_credential.service;

import com.platform.ecom.website.website_api_credential.CreatedWebsiteApiCredentialResponse;
import com.platform.ecom.website.website_api_credential.dto.CreateWebsiteApiCredentialRequest;
import com.platform.ecom.website.website_api_credential.dto.WebsiteApiCredentialResponse;

import java.util.List;

public interface WebsiteApiCredentialService {

    CreatedWebsiteApiCredentialResponse createCredential(
            Long websiteId,
            CreateWebsiteApiCredentialRequest request
    );

    List<WebsiteApiCredentialResponse> getCredentials(Long websiteId);

    void revokeCredential(Long websiteId, Long credentialId);

    boolean verifyCredential(String apiKeyId, String secret);


    Long authenticateAndGetWebsiteId(String apiKeyId, String secret);

}
