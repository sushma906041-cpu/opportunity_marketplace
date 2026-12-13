package com.platform.ecom.website.website_api_credential.repository;

import com.platform.ecom.website.website_api_credential.entity.ApiCredentialStatus;
import com.platform.ecom.website.website_api_credential.entity.WebsiteApiCredential;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WebsiteApiCredentialRepository
                  extends JpaRepository<WebsiteApiCredential , Long> {

    Optional<WebsiteApiCredential> findByApiKeyId(String apiKeyId);

    List<WebsiteApiCredential> findAllByWebsiteId(Long websiteId);

    List<WebsiteApiCredential> findAllByWebsiteIdAndStatus(
            Long websiteId,
            ApiCredentialStatus status
    );

    Optional<WebsiteApiCredential> findByIdAndWebsiteId(
            Long credentialId,
            Long websiteId
    );

}
