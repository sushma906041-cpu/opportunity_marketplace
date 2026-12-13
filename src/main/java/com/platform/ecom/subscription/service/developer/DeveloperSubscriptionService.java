package com.platform.ecom.subscription.service.developer;


import com.platform.ecom.subscription.dto.SubscriptionResponse;
import com.platform.ecom.subscription.dto.UpdateSubscriptionRequest;
import com.platform.ecom.subscription.dto.developer.CreateDeveloperSubscriptionRequest;
import com.platform.ecom.subscription.dto.platform.ChangeSubscriptionPlanRequest;
import com.platform.ecom.subscription.entity.DeveloperSubscription;
import com.platform.ecom.subscription.entity.PlanType;
import com.platform.ecom.subscription.entity.SubscriptionPlan;
import com.platform.ecom.subscription.entity.SubscriptionStatus;
import com.platform.ecom.subscription.repository.DeveloperSubscriptionRepository;
import com.platform.ecom.subscription.repository.SubscriptionPlanRepository;
import com.platform.ecom.website_developer.entity.WebsiteDeveloper;
import com.platform.ecom.website_developer.repository.WebsiteDeveloperRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DeveloperSubscriptionService {

    private final DeveloperSubscriptionRepository subscriptionRepository;
    private final SubscriptionPlanRepository planRepository;
    private final WebsiteDeveloperRepository developerRepository;

    public SubscriptionResponse createSubscription(
            CreateDeveloperSubscriptionRequest request) {

        WebsiteDeveloper developer = developerRepository
                .findById(request.developerId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Developer not found."
                ));

        SubscriptionPlan plan = planRepository.findById(request.planId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Subscription plan not found."
                ));

        if (plan.getPlanType() != PlanType.WEBSITE_DEVELOPER
                || !plan.getActive()) {
            throw new IllegalArgumentException(
                    "Select an active developer plan."
            );
        }

        if (subscriptionRepository.existsByDeveloperIdAndStatus(
                developer.getId(), SubscriptionStatus.ACTIVE)) {
            throw new IllegalStateException(
                    "Developer already has an active subscription."
            );
        }

        DeveloperSubscription subscription =
                new DeveloperSubscription();

        subscription.setDeveloper(developer);
        subscription.setPlan(plan);
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setBasePriceAtStart(plan.getBasePrice());
        subscription.setCurrencyAtStart(plan.getCurrency());
        subscription.setBillingIntervalAtStart(plan.getBillingInterval());
        subscription.setStartDate(
                request.startDate() == null
                        ? LocalDateTime.now()
                        : request.startDate()
        );
        subscription.setEndDate(request.endDate());
        subscription.setAutoRenew(
                request.autoRenew() != null && request.autoRenew()
        );

        return toResponse(subscriptionRepository.save(subscription));
    }

    @Transactional(readOnly = true)
    public SubscriptionResponse getSubscription(Long id) {
        return toResponse(findSubscription(id));
    }

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getDeveloperSubscriptions(
            Long developerId) {

        return subscriptionRepository
                .findByDeveloperIdOrderByCreatedAtDesc(developerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public SubscriptionResponse updateSubscription(
            Long id,
            UpdateSubscriptionRequest request) {

        DeveloperSubscription subscription = findSubscription(id);

        if (request.status() != null) {
            subscription.setStatus(request.status());
        }
        if (request.endDate() != null) {
            subscription.setEndDate(request.endDate());
        }
        if (request.autoRenew() != null) {
            subscription.setAutoRenew(request.autoRenew());
        }

        return toResponse(subscriptionRepository.save(subscription));
    }

    public SubscriptionResponse changePlan(
            Long oldSubscriptionId,
            ChangeSubscriptionPlanRequest request) {

        DeveloperSubscription old = findSubscription(oldSubscriptionId);

        SubscriptionPlan newPlan = planRepository.findById(
                request.newPlanId()
        ).orElseThrow(() -> new EntityNotFoundException(
                "New subscription plan not found."
        ));

        if (newPlan.getPlanType() != PlanType.WEBSITE_DEVELOPER
                || !newPlan.getActive()) {
            throw new IllegalArgumentException(
                    "Select an active developer plan."
            );
        }

        LocalDateTime effectiveDate = request.effectiveAt() == null
                ? LocalDateTime.now()
                : request.effectiveAt();

        old.setStatus(SubscriptionStatus.CANCELLED);
        old.setEndDate(effectiveDate);
        subscriptionRepository.save(old);

        DeveloperSubscription next = new DeveloperSubscription();
        next.setDeveloper(old.getDeveloper());
        next.setPlan(newPlan);
        next.setStatus(SubscriptionStatus.ACTIVE);
        next.setBasePriceAtStart(newPlan.getBasePrice());
        next.setCurrencyAtStart(newPlan.getCurrency());
        next.setBillingIntervalAtStart(newPlan.getBillingInterval());
        next.setStartDate(effectiveDate);
        next.setAutoRenew(old.getAutoRenew());

        return toResponse(subscriptionRepository.save(next));
    }

    private DeveloperSubscription findSubscription(Long id) {
        return subscriptionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Developer subscription not found."
                ));
    }

    private SubscriptionResponse toResponse(
            DeveloperSubscription s) {

        return new SubscriptionResponse(
                s.getId(),
                s.getDeveloper().getId(),
                s.getPlan().getId(),
                s.getPlan().getPlanName(),
                PlanType.WEBSITE_DEVELOPER,
                s.getStatus(),
                s.getBasePriceAtStart(),
                s.getCurrencyAtStart(),
                s.getBillingIntervalAtStart(),
                s.getStartDate(),
                s.getEndDate(),
                s.getNextBillingDate(),
                s.getAutoRenew(),
                s.getCreatedAt()
        );
    }
}
