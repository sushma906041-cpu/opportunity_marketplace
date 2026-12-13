package com.platform.ecom.opportunity.controller;

import com.platform.ecom.opportunity.dto.request.CreateOpportunityRequest;
import com.platform.ecom.opportunity.dto.request.ReviewOpportunityRequest;
import com.platform.ecom.opportunity.dto.request.UpdateOpportunityRequest;
import com.platform.ecom.opportunity.dto.response.OpportunityPublicResponseDto;
import com.platform.ecom.opportunity.dto.response.OpportunityResponseDto;
import com.platform.ecom.opportunity.service.OpportunityService;
import com.platform.ecom.website.website.access.WebsiteRequestResolver;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/opportunities")
public class OpportunityController {

    private final OpportunityService opportunityService;
    private final WebsiteRequestResolver websiteRequestResolver;

    // CREATE
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OpportunityResponseDto createOpportunity(
            @Valid @RequestBody CreateOpportunityRequest request,
            HttpServletRequest httpRequest,
            Authentication authentication
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return opportunityService.createOpportunity(
                websiteId,
                request,
                authentication
        );
    }

    // GET WEBSITE OPPORTUNITIES
    @GetMapping
    public List<OpportunityResponseDto> getOpportunities(
            HttpServletRequest httpRequest,
            Authentication authentication
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return opportunityService.getOpportunities(
                websiteId,
                authentication
        );
    }

    // GET MY OPPORTUNITIES
    @GetMapping("/mine")
    public List<OpportunityResponseDto> getMyOpportunities(
            HttpServletRequest httpRequest,
            Authentication authentication
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return opportunityService.getMyOpportunities(
                websiteId,
                authentication
        );
    }

    // GET BY ID
    @GetMapping("/{opportunityId}")
    public OpportunityResponseDto getOpportunity(
            @PathVariable Long opportunityId,
            HttpServletRequest httpRequest,
            Authentication authentication
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return opportunityService.getOpportunity(
                websiteId,
                opportunityId,
                authentication
        );
    }

    // UPDATE
    @PutMapping("/{opportunityId}")
    public OpportunityResponseDto updateOpportunity(
            @PathVariable Long opportunityId,
            @Valid @RequestBody UpdateOpportunityRequest request,
            HttpServletRequest httpRequest,
            Authentication authentication
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return opportunityService.updateOpportunity(
                websiteId,
                opportunityId,
                request,
                authentication
        );
    }

    // PUBLISH DIRECTLY
    @PatchMapping("/{opportunityId}/publish")
    public OpportunityResponseDto publishOpportunity(
            @PathVariable Long opportunityId,
            HttpServletRequest httpRequest,
            Authentication authentication
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return opportunityService.publishOpportunity(
                websiteId,
                opportunityId,
                authentication
        );
    }

    // APPROVE
    @PatchMapping("/{opportunityId}/approve")
    public OpportunityResponseDto approveOpportunity(
            @PathVariable Long opportunityId,
            HttpServletRequest httpRequest,
            Authentication authentication
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return opportunityService.approveOpportunity(
                websiteId,
                opportunityId,
                authentication
        );
    }

    // REJECT
    @PatchMapping("/{opportunityId}/reject")
    public OpportunityResponseDto rejectOpportunity(
            @PathVariable Long opportunityId,
            @Valid @RequestBody ReviewOpportunityRequest request,
            HttpServletRequest httpRequest,
            Authentication authentication
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return opportunityService.rejectOpportunity(
                websiteId,
                opportunityId,
                request,
                authentication
        );
    }

    // CLOSE
    @PatchMapping("/{opportunityId}/close")
    public OpportunityResponseDto closeOpportunity(
            @PathVariable Long opportunityId,
            HttpServletRequest httpRequest,
            Authentication authentication
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return opportunityService.closeOpportunity(
                websiteId,
                opportunityId,
                authentication
        );
    }

    // PUBLIC PUBLISHED OPPORTUNITIES
    @GetMapping("/public")
    public List<OpportunityPublicResponseDto> getPublicOpportunities(
            HttpServletRequest httpRequest
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return opportunityService.getPublicOpportunities(websiteId);
    }

    // PUBLIC OPPORTUNITY BY SLUG
    @GetMapping("/public/{slug}")
    public OpportunityPublicResponseDto getPublicOpportunity(
            @PathVariable String slug,
            HttpServletRequest httpRequest
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return opportunityService.getPublicOpportunity(
                websiteId,
                slug
        );
    }
}
