package com.platform.ecom.website.website_api_credential.controller;

import com.platform.ecom.website.website_api_credential.CreatedWebsiteApiCredentialResponse;
import com.platform.ecom.website.website_api_credential.service.WebsiteApiCredentialService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.platform.ecom.website.website_api_credential.dto.*;
import com.platform.ecom.website.website_api_credential.service.WebsiteApiCredentialService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/v1/websites/{websiteId}/api-credentials")
@RequiredArgsConstructor
public class WebsiteApiCredentialController {

    private final WebsiteApiCredentialService credentialService;

    @PostMapping
    public ResponseEntity<CreatedWebsiteApiCredentialResponse> createCredential(
            @PathVariable Long websiteId,
            @Valid @RequestBody CreateWebsiteApiCredentialRequest request
    ) {
        return ResponseEntity.ok(
                credentialService.createCredential(websiteId, request)
        );
    }

    @GetMapping
    public ResponseEntity<List<WebsiteApiCredentialResponse>> getCredentials(
            @PathVariable Long websiteId
    ) {
        return ResponseEntity.ok(
                credentialService.getCredentials(websiteId)
        );
    }

    @DeleteMapping("/{credentialId}")
    public ResponseEntity<Void> revokeCredential(
            @PathVariable Long websiteId,
            @PathVariable Long credentialId
    ) {
        credentialService.revokeCredential(websiteId, credentialId);
        return ResponseEntity.noContent().build();
    }

}
