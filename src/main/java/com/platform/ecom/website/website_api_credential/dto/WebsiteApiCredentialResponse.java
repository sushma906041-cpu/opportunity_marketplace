package com.platform.ecom.website.website_api_credential.dto;

import com.platform.ecom.website.website_api_credential.entity.ApiCredentialStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class WebsiteApiCredentialResponse {

    private Long id;
    private Long websiteId;
    private String apiKeyId;
    private String credentialName;
    private ApiCredentialStatus status;
    private LocalDateTime expiresAt;
    private LocalDateTime lastUsedAt;
    private LocalDateTime createdAt;
}
