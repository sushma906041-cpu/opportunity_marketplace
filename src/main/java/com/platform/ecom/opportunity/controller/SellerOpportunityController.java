package com.platform.ecom.opportunity.controller;


import com.platform.ecom.opportunity.dto.pub.OpportunityMediaResponseDto;
import com.platform.ecom.opportunity.dto.seller.OpportunityRequestDto;
import com.platform.ecom.opportunity.dto.seller.OpportunityResponseDto;
import com.platform.ecom.opportunity.dto.seller.OpportunityUpdateDto;
import com.platform.ecom.opportunity.service.SellerOpportunityService;
import com.platform.ecom.opportunity.service.OpportunityMediaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/seller/opportunities")
@RequiredArgsConstructor
public class SellerOpportunityController {

    private final SellerOpportunityService sellerOpportunityService;
    private final OpportunityMediaService opportunityMediaService;

    @PostMapping
    public ResponseEntity<OpportunityResponseDto> createOpportunity(
            @Valid @RequestBody OpportunityRequestDto request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        OpportunityResponseDto response =
                sellerOpportunityService.createOpportunity(
                        request,
                        userDetails
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<OpportunityResponseDto>> getMyOpportunities(
            @AuthenticationPrincipal UserDetails userDetails,
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                sellerOpportunityService.getMyOpportunities(
                        userDetails,
                        pageable
                )
        );
    }

    @GetMapping("/{opportunityId}")
    public ResponseEntity<OpportunityResponseDto> getMyOpportunity(
            @PathVariable Long opportunityId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                sellerOpportunityService.getMyOpportunity(
                        opportunityId,
                        userDetails
                )
        );
    }

    @PutMapping("/{opportunityId}")
    public ResponseEntity<OpportunityResponseDto> updateOpportunity(
            @PathVariable Long opportunityId,
            @Valid @RequestBody OpportunityUpdateDto request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                sellerOpportunityService.updateOpportunity(
                        opportunityId,
                        request,
                        userDetails
                )
        );
    }

    @PostMapping("/{opportunityId}/submit-for-approval")
    public ResponseEntity<OpportunityResponseDto> submitForApproval(
            @PathVariable Long opportunityId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                sellerOpportunityService.submitForApproval(
                        opportunityId,
                        userDetails
                )
        );
    }

    @PostMapping("/{opportunityId}/publish")
    public ResponseEntity<OpportunityResponseDto> publishDirectly(
            @PathVariable Long opportunityId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                sellerOpportunityService.publishDirectly(
                        opportunityId,
                        userDetails
                )
        );
    }

    @PostMapping("/{opportunityId}/close")
    public ResponseEntity<OpportunityResponseDto> closeOpportunity(
            @PathVariable Long opportunityId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                sellerOpportunityService.closeOpportunity(
                        opportunityId,
                        userDetails
                )
        );
    }

    // ---------------- MEDIA ----------------

    @PostMapping(
            value = "/{opportunityId}/media",
            consumes = "multipart/form-data"
    )
    public ResponseEntity<OpportunityMediaResponseDto> uploadMedia(
            @PathVariable Long opportunityId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails
    ) throws IOException {

        OpportunityMediaResponseDto response =
                opportunityMediaService.uploadMedia(
                        opportunityId,
                        file,
                        userDetails
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{opportunityId}/media")
    public ResponseEntity<List<OpportunityMediaResponseDto>> getMyOpportunityMedia(
            @PathVariable Long opportunityId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                opportunityMediaService.getOpportunityMedia(
                        opportunityId,
                        userDetails
                )
        );
    }

    @DeleteMapping("/{opportunityId}/media/{mediaId}")
    public ResponseEntity<Void> deleteMedia(
            @PathVariable Long opportunityId,
            @PathVariable Long mediaId,
            @AuthenticationPrincipal UserDetails userDetails
    ) throws IOException {

        opportunityMediaService.deleteMedia(
                opportunityId,
                mediaId,
                userDetails
        );

        return ResponseEntity.noContent().build();
    }
}
