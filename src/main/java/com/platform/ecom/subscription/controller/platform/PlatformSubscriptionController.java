package com.platform.ecom.subscription.controller.platform;

import com.platform.ecom.subscription.dto.*;
import com.platform.ecom.subscription.dto.developer.CreateDeveloperSubscriptionRequest;
import com.platform.ecom.subscription.dto.platform.ChangeSubscriptionPlanRequest;


import com.platform.ecom.subscription.service.developer.DeveloperSubscriptionService;
import com.platform.ecom.subscription.service.platform.SubscriptionPlanService;
import com.platform.ecom.subscription.service.website.WebsiteSubscriptionService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/platform")
@PreAuthorize("hasAuthority('PLATFORM_OWNER')")
public class PlatformSubscriptionController {

    private final SubscriptionPlanService planService;
    private final WebsiteSubscriptionService websiteSubscriptionService;
    private final DeveloperSubscriptionService developerSubscriptionService;

    public PlatformSubscriptionController(
            SubscriptionPlanService planService,
            WebsiteSubscriptionService websiteSubscriptionService,
            DeveloperSubscriptionService developerSubscriptionService) {

        this.planService = planService;
        this.websiteSubscriptionService = websiteSubscriptionService;
        this.developerSubscriptionService = developerSubscriptionService;
    }

    // =========================================
    // SUBSCRIPTION PLAN MANAGEMENT
    // =========================================

    @PostMapping("/subscription-plans")
    public ResponseEntity<SubscriptionPlanResponse> createPlan(
            @Valid @RequestBody CreateSubscriptionPlanRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(planService.createPlan(request));
    }

    @GetMapping("/subscription-plans")
    public ResponseEntity<List<SubscriptionPlanResponse>> getAllPlans() {

        return ResponseEntity.ok(planService.getAllPlans());
    }

    @GetMapping("/subscription-plans/{planId}")
    public ResponseEntity<SubscriptionPlanResponse> getPlan(
            @PathVariable Long planId) {

        return ResponseEntity.ok(planService.getPlanById(planId));
    }

    @PutMapping("/subscription-plans/{planId}")
    public ResponseEntity<SubscriptionPlanResponse> updatePlan(
            @PathVariable Long planId,
            @Valid @RequestBody UpdateSubscriptionPlanRequest request) {

        return ResponseEntity.ok(
                planService.createUpdatedPlanVersion(planId, request)
        );
    }

    @PatchMapping("/subscription-plans/{planId}/status")
    public ResponseEntity<SubscriptionPlanResponse> changePlanStatus(
            @PathVariable Long planId,
            @RequestParam Boolean active) {

        return ResponseEntity.ok(
                planService.changePlanStatus(planId, active)
        );
    }

    // =========================================
    // WEBSITE OWNER SUBSCRIPTIONS
    // =========================================

    @PostMapping("/website-subscriptions")
    public ResponseEntity<SubscriptionResponse> createWebsiteSubscription(
            @Valid @RequestBody CreateWebsiteSubscriptionRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(websiteSubscriptionService.createSubscription(request));
    }

    @GetMapping("/website-subscriptions/{subscriptionId}")
    public ResponseEntity<SubscriptionResponse> getWebsiteSubscription(
            @PathVariable Long subscriptionId) {

        return ResponseEntity.ok(
                websiteSubscriptionService.getSubscription(subscriptionId)
        );
    }

    @PatchMapping("/website-subscriptions/{subscriptionId}")
    public ResponseEntity<SubscriptionResponse> updateWebsiteSubscription(
            @PathVariable Long subscriptionId,
            @Valid @RequestBody UpdateSubscriptionRequest request) {

        return ResponseEntity.ok(
                websiteSubscriptionService.updateSubscription(
                        subscriptionId,
                        request
                )
        );
    }

  /*  @GetMapping("/website-subscriptions/website/{websiteId}")
    public ResponseEntity<List<SubscriptionResponse>> getWebsiteSubscriptionHistory(
            @PathVariable Long websiteId) {

        return ResponseEntity.ok(
                websiteSubscriptionService.getSubscriptionHistory(websiteId)
        );
    }   */

    // =========================================
    // DEVELOPER SUBSCRIPTIONS
    // =========================================

    @PostMapping("/developer-subscriptions")
    public ResponseEntity<SubscriptionResponse> createDeveloperSubscription(
            @Valid @RequestBody CreateDeveloperSubscriptionRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(developerSubscriptionService.createSubscription(request));
    }

    @GetMapping("/developer-subscriptions/{subscriptionId}")
    public ResponseEntity<SubscriptionResponse> getDeveloperSubscription(
            @PathVariable Long subscriptionId) {

        return ResponseEntity.ok(
                developerSubscriptionService.getSubscription(subscriptionId)
        );
    }

    @PatchMapping("/developer-subscriptions/{subscriptionId}")
    public ResponseEntity<SubscriptionResponse> updateDeveloperSubscription(
            @PathVariable Long subscriptionId,
            @Valid @RequestBody UpdateSubscriptionRequest request) {

        return ResponseEntity.ok(
                developerSubscriptionService.updateSubscription(
                        subscriptionId,
                        request
                )
        );
    }

 /*   @GetMapping("/developer-subscriptions/developer/{developerId}")
    public ResponseEntity<List<SubscriptionResponse>> getDeveloperSubscriptionHistory(
            @PathVariable Long developerId) {

        return ResponseEntity.ok(
                developerSubscriptionService.getSubscriptionHistory(developerId)
        );
    }  */

    @PostMapping("/website-subscriptions/{subscriptionId}/change-plan")
    public ResponseEntity<SubscriptionResponse> changeWebsitePlan(
            @PathVariable Long subscriptionId,
            @Valid @RequestBody ChangeSubscriptionPlanRequest request) {

        return ResponseEntity.ok(
                websiteSubscriptionService.changePlan(
                        subscriptionId,
                        request
                )
        );
    }

    @PostMapping("/developer-subscriptions/{subscriptionId}/change-plan")
    public ResponseEntity<SubscriptionResponse> changeDeveloperPlan(
            @PathVariable Long subscriptionId,
            @Valid @RequestBody ChangeSubscriptionPlanRequest request) {

        return ResponseEntity.ok(
                developerSubscriptionService.changePlan(
                        subscriptionId,
                        request
                )
        );
    }
}
