package com.platform.ecom.website.website.controller;

import com.platform.ecom.website.website.dto.CreateWebsiteRequest;
import com.platform.ecom.website.website.dto.TransferWebsiteOwnershipRequest;
import com.platform.ecom.website.website.dto.UpdateWebsiteRequest;
import com.platform.ecom.website.website.dto.WebsiteResponse;
import com.platform.ecom.website.website.service.WebsiteService;
import com.platform.ecom.website_developer.repository.WebsiteDeveloperRepository;
import com.platform.ecom.website_owner.repository.WebsiteOwnerRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/websites")
@RequiredArgsConstructor
public class WebsiteController {

    private final WebsiteService websiteService;
    private final WebsiteOwnerRepository ownerRepository;
    private final WebsiteDeveloperRepository developerRepository;

    // Both Website Developer and Website Owner can create websites.
    @PostMapping
    public ResponseEntity<WebsiteResponse> createWebsite(
            @Valid @RequestBody CreateWebsiteRequest request,
            Authentication authentication
    ) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        boolean isDeveloper = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_WEBSITE_DEVELOPER"::equals);

        boolean isOwner = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_WEBSITE_OWNER"::equals);

        String email = authentication.getName();

        if (isDeveloper) {

            Long developerId = developerRepository.findByEmail(email)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Website developer not found"
                    ))
                    .getId();

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    websiteService.createWebsite(
                            request,
                            developerId,
                            true
                    )
            );
        }

        if (isOwner) {

            Long ownerId = ownerRepository.findByEmail(email)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Website owner not found"
                    ))
                    .getId();

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    websiteService.createWebsite(
                            request,
                            ownerId,
                            false
                    )
            );
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Only website developers and website owners can create websites"
        );
    }

    @GetMapping("/{websiteId}")
    public ResponseEntity<WebsiteResponse> getWebsite(
            @PathVariable Long websiteId
    ) {
        return ResponseEntity.ok(
                websiteService.getWebsite(websiteId)
        );
    }

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<WebsiteResponse>> getOwnerWebsites(
            @PathVariable Long ownerId
    ) {
        return ResponseEntity.ok(
                websiteService.getMyWebsites(ownerId)
        );
    }

    @GetMapping("/developer/{developerId}/created")
    public ResponseEntity<List<WebsiteResponse>> getDeveloperCreatedWebsites(
            @PathVariable Long developerId
    ) {
        return ResponseEntity.ok(
                websiteService.getDeveloperCreatedWebsites(developerId)
        );
    }

    @PutMapping("/{websiteId}")
    public ResponseEntity<WebsiteResponse> updateWebsite(
            @PathVariable Long websiteId,
            @Valid @RequestBody UpdateWebsiteRequest request
    ) {
        return ResponseEntity.ok(
                websiteService.updateWebsite(websiteId, request)
        );
    }

    @PatchMapping("/{websiteId}/transfer-ownership")
    public ResponseEntity<WebsiteResponse> transferOwnership(
            @PathVariable Long websiteId,
            @Valid @RequestBody TransferWebsiteOwnershipRequest request
    ) {
        return ResponseEntity.ok(
                websiteService.transferOwnership(websiteId, request)
        );
    }

    @DeleteMapping("/{websiteId}")
    public ResponseEntity<Void> deleteWebsite(
            @PathVariable Long websiteId
    ) {
        websiteService.deleteWebsite(websiteId);
        return ResponseEntity.noContent().build();
    }

}
