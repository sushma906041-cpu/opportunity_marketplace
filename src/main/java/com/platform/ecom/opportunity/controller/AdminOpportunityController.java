package com.platform.ecom.opportunity.controller;


import com.platform.ecom.opportunity.dto.seller.OpportunityRejectionRequestDto;
import com.platform.ecom.opportunity.dto.seller.OpportunityResponseDto;
import com.platform.ecom.opportunity.dto.seller.OpportunitySuspensionRequestDto;
import com.platform.ecom.opportunity.service.AdminOpportunityService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/opportunities")
@RequiredArgsConstructor
public class AdminOpportunityController {

    private final AdminOpportunityService adminOpportunityService;

    @GetMapping("/pending")
    public ResponseEntity<Page<OpportunityResponseDto>> getPendingOpportunities(
            @AuthenticationPrincipal UserDetails userDetails,
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                adminOpportunityService.getPendingOpportunities(
                        userDetails,
                        pageable
                )
        );
    }

    @GetMapping("/{opportunityId}")
    public ResponseEntity<OpportunityResponseDto> getOpportunityForReview(
            @PathVariable Long opportunityId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                adminOpportunityService.getOpportunityForReview(
                        opportunityId,
                        userDetails
                )
        );
    }

    @PostMapping("/{opportunityId}/approve")
    public ResponseEntity<OpportunityResponseDto> approveOpportunity(
            @PathVariable Long opportunityId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                adminOpportunityService.approveOpportunity(
                        opportunityId,
                        userDetails
                )
        );
    }

    @PostMapping("/{opportunityId}/reject")
    public ResponseEntity<OpportunityResponseDto> rejectOpportunity(
            @PathVariable Long opportunityId,
            @Valid @RequestBody OpportunityRejectionRequestDto request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                adminOpportunityService.rejectOpportunity(
                        opportunityId,
                        request,
                        userDetails
                )
        );
    }

    @PostMapping("/{opportunityId}/suspend")
    public ResponseEntity<OpportunityResponseDto> suspendOpportunity(
            @PathVariable Long opportunityId,
            @Valid @RequestBody OpportunitySuspensionRequestDto request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                adminOpportunityService.suspendOpportunity(
                        opportunityId,
                        request,
                        userDetails
                )
        );
    }

    @PostMapping("/{opportunityId}/restore")
    public ResponseEntity<OpportunityResponseDto> restoreOpportunity(
            @PathVariable Long opportunityId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                adminOpportunityService.restoreOpportunity(
                        opportunityId,
                        userDetails
                )
        );
    }
}