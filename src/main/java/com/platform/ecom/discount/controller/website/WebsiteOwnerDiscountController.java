package com.platform.ecom.discount.controller.website;

import com.platform.ecom.discount.dto.ApplyDiscountRequest;
import com.platform.ecom.discount.entity.DiscountCodeUsage;
import com.platform.ecom.discount.service.DiscountService;
import com.platform.ecom.website_owner.entity.WebsiteOwner;
import com.platform.ecom.website_owner.repository.WebsiteOwnerRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/website-owner/discounts")
@RequiredArgsConstructor
public class WebsiteOwnerDiscountController {

    private final DiscountService discountService;
    private final WebsiteOwnerRepository ownerRepository;

    @PostMapping("/apply")
    public DiscountCodeUsage applyDiscount(
            @AuthenticationPrincipal UserDetails principal,
            @RequestBody ApplyDiscountRequest request) {

        WebsiteOwner owner = ownerRepository.findByEmail(
                principal.getUsername()
        ).orElseThrow(() -> new EntityNotFoundException(
                "Website owner not found."
        ));

        return discountService.applyToWebsiteSubscription(
                request,
                owner.getId()
        );
    }
}
