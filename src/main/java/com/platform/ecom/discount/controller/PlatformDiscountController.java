package com.platform.ecom.discount.controller;


import com.platform.ecom.discount.dto.*;
import com.platform.ecom.discount.service.DiscountService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/platform/discount-codes")
@PreAuthorize("hasAuthority('PLATFORM_OWNER')")
public class PlatformDiscountController {

    private final DiscountService discountService;

    public PlatformDiscountController(
            DiscountService discountService) {
        this.discountService = discountService;
    }

    // =========================================
    // CREATE / GENERATE DISCOUNT CODE
    // =========================================

    @PostMapping
    public ResponseEntity<DiscountCodeResponse> createDiscountCode(
            @Valid @RequestBody CreateDiscountCodeRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(discountService.createDiscountCode(request));
    }

    // =========================================
    // GET ALL DISCOUNT CODES
    // =========================================

    @GetMapping
    public ResponseEntity<List<DiscountCodeResponse>> getAllDiscountCodes() {

        return ResponseEntity.ok(
                discountService.getAllDiscountCodes()
        );
    }

    // =========================================
    // GET DISCOUNT BY ID
    // =========================================

    @GetMapping("/{discountId}")
    public ResponseEntity<DiscountCodeResponse> getDiscountCode(
            @PathVariable Long discountId) {

        return ResponseEntity.ok(
                discountService.getDiscountCode(discountId)
        );
    }

    // =========================================
    // UPDATE DISCOUNT
    // =========================================

    @PutMapping("/{discountId}")
    public ResponseEntity<DiscountCodeResponse> updateDiscountCode(
            @PathVariable Long discountId,
            @Valid @RequestBody UpdateDiscountCodeRequest request) {

        return ResponseEntity.ok(
                discountService.updateDiscountCode(discountId, request)
        );
    }

    // =========================================
    // ACTIVATE / DEACTIVATE DISCOUNT
    // =========================================

    @PatchMapping("/{discountId}/status")
    public ResponseEntity<DiscountCodeResponse> changeDiscountStatus(
            @PathVariable Long discountId,
            @RequestParam Boolean active) {

        return ResponseEntity.ok(
                discountService.changeDiscountStatus(discountId, active)
        );
    }

    // =========================================
    // VIEW DISCOUNT USAGE
    // =========================================

   /* @GetMapping("/{discountId}/usage")
    public ResponseEntity<?> getDiscountUsage(
            @PathVariable Long discountId) {

        return ResponseEntity.ok(
                discountService.getDiscountUsage(discountId)
        );
    } */
}
