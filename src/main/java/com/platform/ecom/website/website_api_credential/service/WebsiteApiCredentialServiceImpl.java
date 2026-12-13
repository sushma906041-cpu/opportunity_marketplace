package com.platform.ecom.website.website_api_credential.service;

import com.platform.ecom.website.website.entity.Website;
import com.platform.ecom.website.website.repository.WebsiteRepository;
import com.platform.ecom.website.website_api_credential.CreatedWebsiteApiCredentialResponse;
import com.platform.ecom.website.website_api_credential.dto.*;
import com.platform.ecom.website.website_api_credential.entity.*;
import com.platform.ecom.website.website_api_credential.repository.WebsiteApiCredentialRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional

public class WebsiteApiCredentialServiceImpl implements WebsiteApiCredentialService {

    private final WebsiteApiCredentialRepository credentialRepository;
    private final WebsiteRepository websiteRepository;
    private final PasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public CreatedWebsiteApiCredentialResponse createCredential(
            Long websiteId,
            CreateWebsiteApiCredentialRequest request
    ) {
        Website website = websiteRepository.findById(websiteId)
                .orElseThrow(() -> new RuntimeException("Website not found"));

        if (request.getExpiresAt() != null
                && !request.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("Expiration must be in the future");
        }

        String apiKeyId = "wpk_" + UUID.randomUUID()
                .toString().replace("-", "");

        String secret = generateSecret();

        WebsiteApiCredential credential = WebsiteApiCredential.builder()
                .website(website)
                .apiKeyId(apiKeyId)
                .secretHash(passwordEncoder.encode(secret))
                .credentialName(request.getCredentialName())
                .status(ApiCredentialStatus.ACTIVE)
                .expiresAt(request.getExpiresAt())
                .build();

        WebsiteApiCredential saved =
                credentialRepository.save(credential);

        return CreatedWebsiteApiCredentialResponse.builder()
                .credential(toResponse(saved))
                .secret(secret)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<WebsiteApiCredentialResponse> getCredentials(
            Long websiteId
    ) {
        return credentialRepository.findAllByWebsiteId(websiteId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    public void revokeCredential(Long websiteId, Long credentialId) {
        WebsiteApiCredential credential = credentialRepository
                .findByIdAndWebsiteId(credentialId, websiteId)
                .orElseThrow(() ->
                        new RuntimeException("API credential not found"));

        if (credential.getStatus() == ApiCredentialStatus.REVOKED) {
            throw new RuntimeException("Credential is already revoked");
        }

        credential.setStatus(ApiCredentialStatus.REVOKED);
        credential.setRevokedAt(LocalDateTime.now());

        credentialRepository.save(credential);
    }

    @Override
    public boolean verifyCredential(String apiKeyId, String secret) {
        WebsiteApiCredential credential = credentialRepository
                .findByApiKeyId(apiKeyId)
                .orElse(null);

        if (credential == null) {
            return false;
        }

        if (credential.getStatus() != ApiCredentialStatus.ACTIVE) {
            return false;
        }

        if (credential.getExpiresAt() != null
                && credential.getExpiresAt().isBefore(LocalDateTime.now())) {
            credential.setStatus(ApiCredentialStatus.EXPIRED);
            credentialRepository.save(credential);
            return false;
        }

        boolean matches = passwordEncoder.matches(
                secret, credential.getSecretHash()
        );

        if (matches) {
            credential.setLastUsedAt(LocalDateTime.now());
            credentialRepository.save(credential);
        }

        return matches;
    }

    private String generateSecret() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private WebsiteApiCredentialResponse toResponse(
            WebsiteApiCredential credential
    ) {
        return WebsiteApiCredentialResponse.builder()
                .id(credential.getId())
                .websiteId(credential.getWebsite().getId())
                .apiKeyId(credential.getApiKeyId())
                .credentialName(credential.getCredentialName())
                .status(credential.getStatus())
                .expiresAt(credential.getExpiresAt())
                .lastUsedAt(credential.getLastUsedAt())
                .createdAt(credential.getCreatedAt())
                .build();
    }

    //verifing the website request

    @Override
    public Long authenticateAndGetWebsiteId(String apiKeyId, String secret) {

        if (apiKeyId == null || apiKeyId.isBlank()
                || secret == null || secret.isBlank()) {
            return null;
        }

        WebsiteApiCredential credential = credentialRepository
                .findByApiKeyId(apiKeyId)
                .orElse(null);

        if (credential == null
                || credential.getStatus() != ApiCredentialStatus.ACTIVE) {
            return null;
        }

        LocalDateTime now = LocalDateTime.now();

        if (credential.getExpiresAt() != null
                && !credential.getExpiresAt().isAfter(now)) {

            credential.setStatus(ApiCredentialStatus.EXPIRED);
            credentialRepository.save(credential);
            return null;
        }

        if (!passwordEncoder.matches(secret, credential.getSecretHash())) {
            return null;
        }

        credential.setLastUsedAt(now);
        credentialRepository.save(credential);

        return credential.getWebsite().getId();
    }

}
