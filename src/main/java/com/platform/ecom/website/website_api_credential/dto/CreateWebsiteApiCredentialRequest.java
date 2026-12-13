package com.platform.ecom.website.website_api_credential.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CreateWebsiteApiCredentialRequest {

    @NotBlank
    @Size(max = 100)
    private String credentialName;

    // Null means no configured expiration.
    private LocalDateTime expiresAt;
}
