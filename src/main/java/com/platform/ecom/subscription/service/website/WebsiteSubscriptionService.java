package com.platform.ecom.subscription.service.website;

import com.platform.ecom.subscription.dto.CreateWebsiteSubscriptionRequest;
import com.platform.ecom.subscription.dto.SubscriptionResponse;
import com.platform.ecom.subscription.dto.UpdateSubscriptionRequest;
import com.platform.ecom.subscription.dto.platform.ChangeSubscriptionPlanRequest;
import com.platform.ecom.subscription.entity.PlanType;
import com.platform.ecom.subscription.entity.SubscriptionPlan;
import com.platform.ecom.subscription.entity.SubscriptionStatus;
import com.platform.ecom.subscription.entity.WebsiteSubscription;
import com.platform.ecom.subscription.repository.SubscriptionPlanRepository;
import com.platform.ecom.subscription.repository.WebsiteSubscriptionRepository;
import com.platform.ecom.website.website.entity.Website;
import com.platform.ecom.website.website.repository.WebsiteRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class WebsiteSubscriptionService {

    private final WebsiteSubscriptionRepository subscriptionRepository;
    private final SubscriptionPlanRepository planRepository;
    private final WebsiteRepository websiteRepository;

    public SubscriptionResponse createSubscription(
            CreateWebsiteSubscriptionRequest request) {

        Website website = websiteRepository.findById(request.websiteId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Website not found."
                ));

        SubscriptionPlan plan = planRepository.findById(request.planId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Subscription plan not found."
                ));

        if (plan.getPlanType() != PlanType.WEBSITE_OWNER) {
            throw new IllegalArgumentException(
                    "This plan is not for website owners."
            );
        }

        if (!plan.getActive()) {
            throw new IllegalArgumentException(
                    "This subscription plan is inactive."
            );
        }

        if (subscriptionRepository.existsByWebsiteIdAndStatus(
                website.getId(), SubscriptionStatus.ACTIVE)) {
            throw new IllegalStateException(
                    "Website already has an active subscription."
            );
        }

        WebsiteSubscription subscription = new WebsiteSubscription();
        subscription.setWebsite(website);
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
    public java.util.List<SubscriptionResponse> getWebsiteSubscriptions(
            Long websiteId) {

        return subscriptionRepository
                .findByWebsiteIdOrderByCreatedAtDesc(websiteId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public SubscriptionResponse updateSubscription(
            Long id,
            UpdateSubscriptionRequest request) {

        WebsiteSubscription subscription = findSubscription(id);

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

    /*
     * Do not replace the plan on the existing subscription.
     * Close the old record and create a new record for history.
     */
    public SubscriptionResponse changePlan(
            Long oldSubscriptionId,
            ChangeSubscriptionPlanRequest request) {

        WebsiteSubscription old = findSubscription(oldSubscriptionId);

        SubscriptionPlan newPlan = planRepository.findById(
                request.newPlanId()
        ).orElseThrow(() -> new EntityNotFoundException(
                "New subscription plan not found."
        ));

        if (newPlan.getPlanType() != PlanType.WEBSITE_OWNER
                || !newPlan.getActive()) {
            throw new IllegalArgumentException(
                    "Select an active website-owner plan."
            );
        }

        LocalDateTime effectiveDate = request.effectiveAt() == null
                ? LocalDateTime.now()
                : request.effectiveAt();

        old.setStatus(SubscriptionStatus.CANCELLED);
        old.setEndDate(effectiveDate);
        subscriptionRepository.save(old);

        WebsiteSubscription next = new WebsiteSubscription();
        next.setWebsite(old.getWebsite());
        next.setPlan(newPlan);
        next.setStatus(SubscriptionStatus.ACTIVE);
        next.setBasePriceAtStart(newPlan.getBasePrice());
        next.setCurrencyAtStart(newPlan.getCurrency());
        next.setBillingIntervalAtStart(newPlan.getBillingInterval());
        next.setStartDate(effectiveDate);
        next.setAutoRenew(old.getAutoRenew());

        return toResponse(subscriptionRepository.save(next));
    }

    private WebsiteSubscription findSubscription(Long id) {
        return subscriptionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Website subscription not found."
                ));
    }

    private SubscriptionResponse toResponse(
            WebsiteSubscription s) {

        return new SubscriptionResponse(
                s.getId(),
                s.getWebsite().getId(),
                s.getPlan().getId(),
                s.getPlan().getPlanName(),
                PlanType.WEBSITE_OWNER,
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
