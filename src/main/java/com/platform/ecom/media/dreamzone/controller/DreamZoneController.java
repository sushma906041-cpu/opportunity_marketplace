package com.platform.ecom.media.dreamzone.controller;

import com.platform.ecom.media.dreamzone.dto.request.GenerateDreamZoneRequest;
import com.platform.ecom.media.dreamzone.dto.response.DreamZoneCalculationResponse;
import com.platform.ecom.media.dreamzone.dto.response.DreamZoneCountryResponse;
import com.platform.ecom.media.dreamzone.service.DreamZoneService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/dreamzone")
@RequiredArgsConstructor
public class DreamZoneController {

    private final DreamZoneService dreamZoneService;

    @GetMapping("/countries")
    public List<DreamZoneCountryResponse> getCountries(
            @RequestAttribute("WEBSITE_ID") Long websiteId) {
        return dreamZoneService.getCountries();
    }

    @PostMapping("/calculations")
    @ResponseStatus(HttpStatus.CREATED)
    public DreamZoneCalculationResponse generate(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            Authentication authentication,
            @Valid @RequestBody GenerateDreamZoneRequest request) {
        return dreamZoneService.generate(websiteId, authenticatedSubject(authentication), request);
    }

    @GetMapping("/calculations/my")
    public List<DreamZoneCalculationResponse> getMyCalculations(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            Authentication authentication) {
        return dreamZoneService.getMyCalculations(websiteId, authenticatedSubject(authentication));
    }

    @GetMapping("/calculations/{calculationId}")
    public DreamZoneCalculationResponse getCalculation(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            Authentication authentication,
            @PathVariable Long calculationId) {
        return dreamZoneService.getMyCalculation(
                websiteId, authenticatedSubject(authentication), calculationId);
    }

    private String authenticatedSubject(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getName() == null || authentication.getName().isBlank()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Authentication required");
        }
        return authentication.getName();
    }
}
