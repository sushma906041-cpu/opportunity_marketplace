package com.platform.ecom.subscription.controller.developer;

import com.platform.ecom.subscription.dto.SubscriptionResponse;
import com.platform.ecom.subscription.service.developer.DeveloperSubscriptionService;
import com.platform.ecom.website_developer.entity.WebsiteDeveloper;
import com.platform.ecom.website_developer.repository.WebsiteDeveloperRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/developer/subscriptions")
@RequiredArgsConstructor
public class DeveloperSubscriptionController {

    private final DeveloperSubscriptionService subscriptionService;
    private final WebsiteDeveloperRepository developerRepository;

    @GetMapping("/my")
    public List<SubscriptionResponse> getMySubscriptions(
            @AuthenticationPrincipal UserDetails principal) {

        WebsiteDeveloper developer = developerRepository.findByEmail(
                principal.getUsername()
        ).orElseThrow(() -> new EntityNotFoundException(
                "Developer account not found."
        ));

        return subscriptionService.getDeveloperSubscriptions(
                developer.getId()
        );
    }
}
