package com.platform.ecom.opportunity.controller;


import com.platform.ecom.opportunity.dto.pub.OpportunityPublicResponseDto;
import com.platform.ecom.opportunity.service.BrokerOpportunityService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/broker/opportunities")
@RequiredArgsConstructor

public class BrokerOpportunityController {

    private final BrokerOpportunityService brokerOpportunityService;

    @GetMapping
    public ResponseEntity<Page<OpportunityPublicResponseDto>> getPublishedOpportunities(
            @AuthenticationPrincipal UserDetails userDetails,
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                brokerOpportunityService.getPublishedOpportunities(
                        userDetails,
                        pageable
                )
        );
    }

    @GetMapping("/{opportunityId}")
    public ResponseEntity<OpportunityPublicResponseDto> getPublishedOpportunity(
            @PathVariable Long opportunityId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                brokerOpportunityService.getPublishedOpportunity(
                        opportunityId,
                        userDetails
                )
        );
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<OpportunityPublicResponseDto> getPublishedOpportunityBySlug(
            @PathVariable String slug,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                brokerOpportunityService.getPublishedOpportunityBySlug(
                        slug,
                        userDetails
                )
        );
    }
}
