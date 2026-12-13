package com.platform.ecom.subscription.controller.website;

import com.platform.ecom.subscription.dto.SubscriptionResponse;
import com.platform.ecom.subscription.service.website.WebsiteSubscriptionService;
import com.platform.ecom.website.website.repository.WebsiteRepository;
import com.platform.ecom.website_owner.entity.WebsiteOwner;
import com.platform.ecom.website_owner.repository.WebsiteOwnerRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/website-owner/subscriptions")
@RequiredArgsConstructor
public class WebsiteOwnerSubscriptionController {

    private final WebsiteSubscriptionService subscriptionService;
    private final WebsiteOwnerRepository ownerRepository;
    private final WebsiteRepository websiteRepository;

    @GetMapping("/my")
    public List<SubscriptionResponse> getMySubscriptions(
            @AuthenticationPrincipal UserDetails principal) {

        WebsiteOwner owner = ownerRepository.findByEmail(
                principal.getUsername()
        ).orElseThrow(() -> new EntityNotFoundException(
                "Website owner account not found."
        ));

        // Assumes Website has an owner relationship named "owner".
        return websiteRepository.findByOwnerId(owner.getId())
                .stream()
                .flatMap(website ->
                        subscriptionService.getWebsiteSubscriptions(
                                website.getId()
                        ).stream())
                .toList();
    }
}
