package com.platform.ecom.website.website_api_credential;

import com.platform.ecom.website.website_api_credential.dto.WebsiteApiCredentialResponse;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CreatedWebsiteApiCredentialResponse {

    private WebsiteApiCredentialResponse credential;

    // Display this once. Do not store or return it again.
    private String secret;
}
