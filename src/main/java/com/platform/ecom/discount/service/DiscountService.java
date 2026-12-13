package com.platform.ecom.discount.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.platform.ecom.discount.dto.*;
import com.platform.ecom.discount.entity.*;
import com.platform.ecom.discount.repository.*;
import com.platform.ecom.subscription.entity.*;
import com.platform.ecom.subscription.repository.*;
import jakarta.persistence.EntityNotFoundException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;


@Service
@RequiredArgsConstructor
@Transactional
public class DiscountService {

    private final DiscountCodeRepository discountRepository;
    private final DiscountCodeUsageRepository usageRepository;
    private final WebsiteSubscriptionRepository websiteSubscriptionRepository;
    private final DeveloperSubscriptionRepository developerSubscriptionRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public DiscountCodeResponse createDiscountCode(
            CreateDiscountCodeRequest request) {

        String code = request.code() == null
                || request.code().isBlank()
                ? generateUniqueCode()
                : request.code().trim().toUpperCase(Locale.ROOT);

        if (discountRepository.existsByCodeIgnoreCase(code)) {
            throw new IllegalArgumentException(
                    "Discount code already exists."
            );
        }

        validateDiscountValue(
                request.discountType(),
                request.discountValue()
        );

        DiscountCode discount = new DiscountCode();
        discount.setCode(code);
        discount.setDescription(request.description());
        discount.setDiscountType(request.discountType());
        discount.setDiscountValue(request.discountValue());
        discount.setApplicablePlanType(request.applicablePlanType());
        discount.setValidFrom(request.validFrom());
        discount.setValidUntil(request.validUntil());
        discount.setMaxUsage(request.maxUsage());
        discount.setMaxUsagePerAccount(request.maxUsagePerAccount());
        discount.setActive(true);

        return toResponse(discountRepository.save(discount));
    }

    @Transactional(readOnly = true)
    public List<DiscountCodeResponse> getAllDiscountCodes() {
        return discountRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DiscountCodeResponse getDiscountCode(Long id) {
        return toResponse(findDiscount(id));
    }

    public DiscountCodeResponse updateDiscountCode(
            Long id,
            UpdateDiscountCodeRequest request) {

        DiscountCode discount = findDiscount(id);

        validateDiscountValue(
                discount.getDiscountType(),
                request.discountValue()
        );

        discount.setDescription(request.description());
        discount.setDiscountValue(request.discountValue());
        discount.setValidFrom(request.validFrom());
        discount.setValidUntil(request.validUntil());
        discount.setMaxUsage(request.maxUsage());
        discount.setMaxUsagePerAccount(request.maxUsagePerAccount());

        return toResponse(discountRepository.save(discount));
    }

    public DiscountCodeResponse changeDiscountStatus(
            Long id,
            boolean active) {

        DiscountCode discount = findDiscount(id);
        discount.setActive(active);

        return toResponse(discountRepository.save(discount));
    }

    /*
     * Apply to a website subscription.
     * The controller must first verify that the authenticated owner
     * owns the website attached to this subscription.
     */
    public DiscountCodeUsage applyToWebsiteSubscription(
            ApplyDiscountRequest request,
            Long ownerId) {

        if (request.websiteSubscriptionId() == null
                || request.developerSubscriptionId() != null) {
            throw new IllegalArgumentException(
                    "Provide only a website subscription ID."
            );
        }

        WebsiteSubscription subscription =
                websiteSubscriptionRepository.findById(
                        request.websiteSubscriptionId()
                ).orElseThrow(() -> new EntityNotFoundException(
                        "Website subscription not found."
                ));

        if (!subscription.getWebsite().getOwner().getId().equals(ownerId)) {
            throw new SecurityException(
                    "You cannot apply a discount to another owner's website."
            );
        }

        return redeem(
                request,
                subscription.getPlan().getPlanType(),
                subscription.getBasePriceAtStart(),
                "WEBSITE_OWNER",
                ownerId,
                subscription,
                null
        );
    }

    /*
     * Apply to a developer subscription.
     * The developer ID is resolved from the authenticated principal.
     */
    public DiscountCodeUsage applyToDeveloperSubscription(
            ApplyDiscountRequest request,
            Long developerId) {

        if (request.developerSubscriptionId() == null
                || request.websiteSubscriptionId() != null) {
            throw new IllegalArgumentException(
                    "Provide only a developer subscription ID."
            );
        }

        DeveloperSubscription subscription =
                developerSubscriptionRepository.findById(
                        request.developerSubscriptionId()
                ).orElseThrow(() -> new EntityNotFoundException(
                        "Developer subscription not found."
                ));

        if (!subscription.getDeveloper().getId().equals(developerId)) {
            throw new SecurityException(
                    "You cannot apply a discount to another developer's subscription."
            );
        }

        return redeem(
                request,
                subscription.getPlan().getPlanType(),
                subscription.getBasePriceAtStart(),
                "WEBSITE_DEVELOPER",
                developerId,
                null,
                subscription
        );
    }

    private DiscountCodeUsage redeem(
            ApplyDiscountRequest request,
            PlanType planType,
            BigDecimal originalAmount,
            String accountType,
            Long accountId,
            WebsiteSubscription websiteSubscription,
            DeveloperSubscription developerSubscription) {

        if (request.idempotencyKey() == null
                || request.idempotencyKey().isBlank()) {
            throw new IllegalArgumentException(
                    "An idempotency key is required."
            );
        }

        var existing = usageRepository.findByIdempotencyKey(
                request.idempotencyKey()
        );

        if (existing.isPresent()) {
            return existing.get();
        }

        DiscountCode discount = discountRepository
                .findByCodeIgnoreCase(request.code())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid discount code."
                ));

        LocalDateTime now = LocalDateTime.now();

        if (!discount.getActive()
                || discount.getValidFrom().isAfter(now)
                || discount.getValidUntil().isBefore(now)) {
            throw new IllegalArgumentException(
                    "Discount code is inactive or expired."
            );
        }

        if (discount.getApplicablePlanType() != null
                && discount.getApplicablePlanType() != planType) {
            throw new IllegalArgumentException(
                    "Discount is not valid for this subscription type."
            );
        }

        long totalUses = usageRepository.countByDiscountCodeIdAndStatus(
                discount.getId(),
                DiscountUsageStatus.APPLIED
        );

        if (discount.getMaxUsage() != null
                && totalUses >= discount.getMaxUsage()) {
            throw new IllegalArgumentException(
                    "Discount usage limit reached."
            );
        }

        long accountUses =
                usageRepository
                        .countByDiscountCodeIdAndAccountTypeAndAccountIdAndStatus(
                                discount.getId(),
                                accountType,
                                accountId,
                                DiscountUsageStatus.APPLIED
                        );

        if (discount.getMaxUsagePerAccount() != null
                && accountUses >= discount.getMaxUsagePerAccount()) {
            throw new IllegalArgumentException(
                    "You have reached the usage limit for this discount."
            );
        }

        BigDecimal discountAmount = calculateDiscount(
                discount,
                originalAmount
        );

        DiscountCodeUsage usage = new DiscountCodeUsage();
        usage.setDiscountCode(discount);
        usage.setWebsiteSubscription(websiteSubscription);
        usage.setDeveloperSubscription(developerSubscription);
        usage.setAccountType(accountType);
        usage.setAccountId(accountId);
        usage.setOriginalAmount(originalAmount);
        usage.setDiscountAmount(discountAmount);
        usage.setFinalAmount(originalAmount.subtract(discountAmount));
        usage.setStatus(DiscountUsageStatus.APPLIED);
        usage.setIdempotencyKey(request.idempotencyKey());
        usage.setUsedAt(now);

        return usageRepository.save(usage);
    }

    private BigDecimal calculateDiscount(
            DiscountCode discount,
            BigDecimal originalAmount) {

        BigDecimal amount;

        if (discount.getDiscountType() == DiscountType.PERCENTAGE) {
            amount = originalAmount
                    .multiply(discount.getDiscountValue())
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        } else {
            amount = discount.getDiscountValue();
        }

        if (amount.compareTo(originalAmount) > 0) {
            amount = originalAmount;
        }

        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private void validateDiscountValue(
            DiscountType type,
            BigDecimal value) {

        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Discount value must be greater than zero."
            );
        }

        if (type == DiscountType.PERCENTAGE
                && value.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException(
                    "Percentage discount cannot exceed 100."
            );
        }
    }

    private String generateUniqueCode() {
        String characters = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

        for (int attempt = 0; attempt < 10; attempt++) {
            StringBuilder code = new StringBuilder("EUWEB-");

            for (int i = 0; i < 8; i++) {
                code.append(
                        characters.charAt(
                                secureRandom.nextInt(characters.length())
                        )
                );
            }

            if (!discountRepository.existsByCodeIgnoreCase(
                    code.toString())) {
                return code.toString();
            }
        }

        throw new IllegalStateException(
                "Could not generate a unique discount code."
        );
    }

    private DiscountCode findDiscount(Long id) {
        return discountRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Discount code not found."
                ));
    }

    private DiscountCodeResponse toResponse(DiscountCode discount) {
        return new DiscountCodeResponse(
                discount.getId(),
                discount.getCode(),
                discount.getDescription(),
                discount.getDiscountType(),
                discount.getDiscountValue(),
                discount.getApplicablePlanType(),
                discount.getValidFrom(),
                discount.getValidUntil(),
                discount.getMaxUsage(),
                discount.getMaxUsagePerAccount(),
                discount.getActive(),
                discount.getCreatedAt()
        );
    }
}
