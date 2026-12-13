package com.platform.ecom.subscription.service.platform;


import com.platform.ecom.subscription.dto.CreateSubscriptionPlanRequest;
import com.platform.ecom.subscription.dto.SubscriptionPlanResponse;
import com.platform.ecom.subscription.dto.UpdateSubscriptionPlanRequest;
import com.platform.ecom.subscription.dto.platform.PlanFeatureResponse;
import com.platform.ecom.subscription.entity.*;
import com.platform.ecom.subscription.repository.SubscriptionPlanRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SubscriptionPlanService {

    private final SubscriptionPlanRepository planRepository;

    public SubscriptionPlanResponse createPlan(
            CreateSubscriptionPlanRequest request) {

        if (planRepository.existsByPlanCodeAndVersion(
                request.planCode(), 1)) {
            throw new IllegalArgumentException(
                    "Plan code already exists."
            );
        }

        SubscriptionPlan plan = new SubscriptionPlan();

        plan.setPlanName(request.planName());
        plan.setPlanCode(request.planCode().toUpperCase());
        plan.setVersion(1);
        plan.setPlanType(request.planType());
        plan.setDescription(request.description());
        plan.setBasePrice(request.basePrice());
        plan.setCurrency(request.currency());
        plan.setBillingInterval(request.billingInterval());
        plan.setActive(true);

        if (request.features() != null) {
            request.features().forEach(featureRequest -> {
                SubscriptionPlanFeature feature =
                        new SubscriptionPlanFeature();

                feature.setFeatureCode(featureRequest.featureCode());
                feature.setResourceCode(
                        featureRequest.resourceCode() == null
                                ? "*"
                                : featureRequest.resourceCode()
                );
                feature.setIncludedQuantity(
                        featureRequest.includedQuantity()
                );
                feature.setUnit(featureRequest.unit());
                feature.setOverageAllowed(
                        featureRequest.overageAllowed()
                );
                feature.setOverageUnitSize(
                        featureRequest.overageUnitSize()
                );
                feature.setOverageUnitPrice(
                        featureRequest.overageUnitPrice()
                );

                plan.addFeature(feature);
            });
        }

        return toPlanResponse(planRepository.save(plan));
    }

    @Transactional(readOnly = true)
    public List<SubscriptionPlanResponse> getAllPlans() {
        return planRepository.findAll()
                .stream()
                .map(this::toPlanResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SubscriptionPlanResponse> getActivePlans(
            PlanType planType) {

        return planRepository.findByPlanTypeAndActiveTrue(planType)
                .stream()
                .map(this::toPlanResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SubscriptionPlanResponse getPlanById(Long planId) {
        return toPlanResponse(findPlan(planId));
    }

    /*
     * Updating a plan creates a new version.
     * Existing subscriptions continue referencing the old version.
     */
    public SubscriptionPlanResponse createUpdatedPlanVersion(
            Long planId,
            UpdateSubscriptionPlanRequest request) {

        SubscriptionPlan oldPlan = findPlan(planId);

        Integer nextVersion = oldPlan.getVersion() + 1;

        SubscriptionPlan newPlan = new SubscriptionPlan();

        newPlan.setPlanName(request.planName());
        newPlan.setPlanCode(oldPlan.getPlanCode());
        newPlan.setVersion(nextVersion);
        newPlan.setPlanType(oldPlan.getPlanType());
        newPlan.setDescription(request.description());
        newPlan.setBasePrice(request.basePrice());
        newPlan.setCurrency(request.currency());
        newPlan.setBillingInterval(request.billingInterval());
        newPlan.setActive(true);

        if (request.features() != null) {
            request.features().forEach(featureRequest -> {
                SubscriptionPlanFeature feature =
                        new SubscriptionPlanFeature();

                feature.setFeatureCode(featureRequest.featureCode());
                feature.setResourceCode(
                        featureRequest.resourceCode() == null
                                ? "*"
                                : featureRequest.resourceCode()
                );
                feature.setIncludedQuantity(
                        featureRequest.includedQuantity()
                );
                feature.setUnit(featureRequest.unit());
                feature.setOverageAllowed(
                        featureRequest.overageAllowed()
                );
                feature.setOverageUnitSize(
                        featureRequest.overageUnitSize()
                );
                feature.setOverageUnitPrice(
                        featureRequest.overageUnitPrice()
                );


                newPlan.addFeature(feature);
            });
        }

        return toPlanResponse(planRepository.save(newPlan));
    }

    public SubscriptionPlanResponse changePlanStatus(
            Long planId,
            boolean active) {

        SubscriptionPlan plan = findPlan(planId);
        plan.setActive(active);

        return toPlanResponse(planRepository.save(plan));
    }

    private SubscriptionPlan findPlan(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Subscription plan not found: " + id
                        ));
    }

    private SubscriptionPlanResponse toPlanResponse(
            SubscriptionPlan plan) {

        var features = plan.getFeatures()
                .stream()
                .map(feature -> new PlanFeatureResponse(
                        feature.getId(),
                        feature.getFeatureCode(),
                        feature.getResourceCode(),
                        feature.getIncludedQuantity(),
                        feature.getUnit(),
                        feature.getOverageAllowed(),
                        feature.getOverageUnitSize(),
                        feature.getOverageUnitPrice()

                ))
                .toList();

        return new SubscriptionPlanResponse(
                plan.getId(),
                plan.getPlanName(),
                plan.getPlanCode(),
                plan.getVersion(),
                plan.getPlanType(),
                plan.getDescription(),
                plan.getBasePrice(),
                plan.getCurrency(),
                plan.getBillingInterval(),
                plan.getActive(),
                features,
                plan.getCreatedAt()
        );
    }
}
