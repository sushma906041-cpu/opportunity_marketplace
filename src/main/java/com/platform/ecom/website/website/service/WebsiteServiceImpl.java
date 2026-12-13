package com.platform.ecom.website.website.service;


import com.platform.ecom.website.website.dto.CreateWebsiteRequest;
import com.platform.ecom.website.website.dto.TransferWebsiteOwnershipRequest;
import com.platform.ecom.website.website.dto.UpdateWebsiteRequest;
import com.platform.ecom.website.website.dto.WebsiteResponse;
import com.platform.ecom.website.website.entity.Website;
import com.platform.ecom.website.website.entity.WebsiteStatus;
import com.platform.ecom.website.website.repository.WebsiteRepository;
import com.platform.ecom.website_developer.entity.DeveloperStatus;
import com.platform.ecom.website_owner.entity.WebsiteOwner;
import com.platform.ecom.website_owner.repository.WebsiteOwnerRepository;
import com.platform.ecom.website_developer.entity.WebsiteDeveloper;
import com.platform.ecom.website_developer.repository.WebsiteDeveloperRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@RequiredArgsConstructor
@Transactional
public class WebsiteServiceImpl implements WebsiteService{

    private final WebsiteRepository websiteRepository;
    private final WebsiteOwnerRepository ownerRepository;
    private final WebsiteDeveloperRepository developerRepository;


    @Override
    public WebsiteResponse createWebsite(
            CreateWebsiteRequest request,
            Long currentAccountId,
            boolean createdByDeveloper
    ) {

        WebsiteOwner owner = null;
        WebsiteDeveloper developer = null;

        // Developer creates website
        if (createdByDeveloper) {

            developer = developerRepository.findById(currentAccountId)
                    .orElseThrow(() ->
                            new RuntimeException("Website developer not found"));

            if (!developer.isEmailVerified()
                    || developer.getStatus() != DeveloperStatus.ACTIVE) {
                throw new RuntimeException("Developer account is not active");
            }

        } else {

            // Website owner creates website
            owner = ownerRepository.findById(currentAccountId)
                    .orElseThrow(() ->
                            new RuntimeException("Website owner not found"));

            if (!owner.isEnabled() || !owner.isEmailVerified()) {
                throw new RuntimeException("Website owner account is not active");
            }
        }

        String domain = request.getDomain().trim().toLowerCase();

        if (websiteRepository.existsByDomain(domain)) {
            throw new RuntimeException("Domain is already registered");
        }

        Website website = Website.builder()
                .websiteName(request.getWebsiteName())
                .domain(domain)
                .description(request.getDescription())
                .owner(owner)
                .createdByDeveloper(developer)
                .status(WebsiteStatus.ACTIVE)
                .build();

        return toResponse(websiteRepository.save(website));
    }


    @Override
    @Transactional(readOnly = true)
    public WebsiteResponse getWebsite(Long websiteId) {
        return toResponse(findWebsite(websiteId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<WebsiteResponse> getMyWebsites(Long ownerId) {
        return websiteRepository.findAllByOwnerId(ownerId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<WebsiteResponse> getDeveloperCreatedWebsites(Long developerId) {
        return websiteRepository.findAllByCreatedByDeveloperId(developerId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    public WebsiteResponse updateWebsite(
            Long websiteId,
            UpdateWebsiteRequest request
    ) {
        Website website = findWebsite(websiteId);

        if (request.getWebsiteName() != null) {
            website.setWebsiteName(request.getWebsiteName());
        }

        if (request.getDescription() != null) {
            website.setDescription(request.getDescription());
        }

        if (request.getDomain() != null) {
            String domain = request.getDomain().trim().toLowerCase();

            websiteRepository.findByDomain(domain)
                    .filter(existing -> !existing.getId().equals(websiteId))
                    .ifPresent(existing -> {
                        throw new RuntimeException("Domain is already registered");
                    });

            website.setDomain(domain);
        }

        return toResponse(websiteRepository.save(website));
    }

    @Override
    public WebsiteResponse transferOwnership(
            Long websiteId,
            TransferWebsiteOwnershipRequest request
    ) {
        Website website = findWebsite(websiteId);

        WebsiteOwner newOwner = ownerRepository.findById(
                request.getNewOwnerId()
        ).orElseThrow(() ->
                new RuntimeException("New website owner not found"));

        website.setOwner(newOwner);

        // Deliberately do not modify createdByDeveloper.
        // Membership access is managed separately.

        return toResponse(websiteRepository.save(website));
    }

    @Override
    public void deleteWebsite(Long websiteId) {
        Website website = findWebsite(websiteId);

        // Soft delete: preserve subscriptions, invitations, usage and audit history.
        website.setStatus(WebsiteStatus.DELETED);
        websiteRepository.save(website);
    }

    private Website findWebsite(Long id) {
        return websiteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Website not found"));
    }

    private WebsiteResponse toResponse(Website website) {
        return WebsiteResponse.builder()
                .id(website.getId())
                .websiteName(website.getWebsiteName())
                .domain(website.getDomain())
                .description(website.getDescription())
                .currentOwnerId( website.getOwner() == null ? null : website.getOwner().getId())
                .currentOwnerEmail(website.getOwner() == null ? null : website.getOwner().getEmail())
                .createdByDeveloperId(
                        website.getCreatedByDeveloper() == null
                                ? null
                                : website.getCreatedByDeveloper().getId()
                )
                .status(website.getStatus())
                .createdAt(website.getCreatedAt())
                .updatedAt(website.getUpdatedAt())
                .build();
        /*
        This gives you two valid flows:
1. Website Owner creates a website → owner is assigned immediately.
2. Developer creates a website → owner can initially be null, and the developer can transfer it to the client later.
         */
    }
}
