package com.platform.ecom.opportunity.service;

import com.platform.ecom.auth.entity.Role;
import com.platform.ecom.auth.entity.User;
import com.platform.ecom.auth.repository.UserRepository;

import com.platform.ecom.opportunity.dto.pub.OpportunityPublicResponseDto;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InvestorOpportunityService {

    private final UserRepository userRepository;
    private final PublicOpportunityService publicOpportunityService;

    public Page<OpportunityPublicResponseDto> getPublishedOpportunities(
            UserDetails userDetails,
            Pageable pageable
    ) {

        getAuthenticatedInvestor(userDetails);

        return publicOpportunityService.getPublishedOpportunities(pageable);
    }

    public OpportunityPublicResponseDto getPublishedOpportunity(
            Long opportunityId,
            UserDetails userDetails
    ) {

        getAuthenticatedInvestor(userDetails);

        return publicOpportunityService.getPublishedOpportunity(
                opportunityId
        );
    }

    public OpportunityPublicResponseDto getPublishedOpportunityBySlug(
            String slug,
            UserDetails userDetails
    ) {

        getAuthenticatedInvestor(userDetails);

        return publicOpportunityService.getPublishedOpportunityBySlug(
                slug
        );
    }

    private User getAuthenticatedInvestor(UserDetails userDetails) {

        if (userDetails == null) {
            throw new AccessDeniedException(
                    "Authentication is required."
            );
        }

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() ->
                        new AccessDeniedException("User account not found.")
                );

        if (!user.isEnabled()) {
            throw new AccessDeniedException(
                    "Your account is disabled."
            );
        }

        if (user.getRole() != Role.GREEN_INVESTOR) {
            throw new AccessDeniedException(
                    "Only green investors can access investor opportunity services."
            );
        }

        return user;
    }
}