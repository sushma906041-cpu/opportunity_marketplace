package com.platform.ecom.discount.controller.developer;

import com.platform.ecom.discount.dto.ApplyDiscountRequest;
import com.platform.ecom.discount.entity.DiscountCodeUsage;
import com.platform.ecom.discount.service.DiscountService;
import com.platform.ecom.website_developer.entity.WebsiteDeveloper;
import com.platform.ecom.website_developer.repository.WebsiteDeveloperRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/developer/discounts")
@RequiredArgsConstructor
public class DeveloperDiscountController {

    private final DiscountService discountService;
    private final WebsiteDeveloperRepository developerRepository;

    @PostMapping("/apply")
    public DiscountCodeUsage applyDiscount(
            @AuthenticationPrincipal UserDetails principal,
            @RequestBody ApplyDiscountRequest request) {

        WebsiteDeveloper developer = developerRepository.findByEmail(
                principal.getUsername()
        ).orElseThrow(() -> new EntityNotFoundException(
                "Developer account not found."
        ));

        return discountService.applyToDeveloperSubscription(
                request,
                developer.getId()
        );
    }
}
