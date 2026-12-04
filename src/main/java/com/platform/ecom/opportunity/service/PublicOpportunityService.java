package com.platform.ecom.opportunity.service;



import com.platform.ecom.auth.entity.Role;
import com.platform.ecom.auth.entity.User;
import com.platform.ecom.auth.repository.UserRepository;

import com.platform.ecom.category.entity.Category;
import com.platform.ecom.opportunity.dto.pub.OpportunityPublicResponseDto;
import com.platform.ecom.opportunity.entity.Opportunity;
import com.platform.ecom.opportunity.entity.OpportunityStatus;
import com.platform.ecom.opportunity.repository.OpportunityRepository;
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
public class PublicOpportunityService {
    private final OpportunityRepository opportunityRepository;

    public Page<OpportunityPublicResponseDto> getPublishedOpportunities(
            Pageable pageable
    ) {

        return opportunityRepository
                .findAllByStatusOrderByPublishedAtDesc(
                        OpportunityStatus.PUBLISHED,
                        pageable
                )
                .map(this::mapToPublicResponse);
    }

    public OpportunityPublicResponseDto getPublishedOpportunity(
            Long opportunityId
    ) {

        Opportunity opportunity = opportunityRepository
                .findByIdAndStatus(
                        opportunityId,
                        OpportunityStatus.PUBLISHED
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Published opportunity not found."
                        )
                );

        return mapToPublicResponse(opportunity);
    }

    public OpportunityPublicResponseDto getPublishedOpportunityBySlug(
            String slug
    ) {

        Opportunity opportunity = opportunityRepository
                .findBySlugAndStatus(
                        slug,
                        OpportunityStatus.PUBLISHED
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Published opportunity not found."
                        )
                );

        return mapToPublicResponse(opportunity);
    }

    /*
     * Shared mapper used by BrokerOpportunityService
     * and InvestorOpportunityService.
     */
    private OpportunityPublicResponseDto mapToPublicResponse(
            Opportunity opportunity
    ) {

        Category category = opportunity.getCategory();

        return new OpportunityPublicResponseDto(
                opportunity.getId(),

                opportunity.getTitle(),
                opportunity.getSlug(),

                opportunity.getShortDescription(),
                opportunity.getDetailedDescription(),

                opportunity.getOpportunityType(),
                opportunity.getTechnologyInformation(),

                opportunity.getCountry(),
                opportunity.getTerritory(),
                opportunity.getIndustry(),

                opportunity.getProjectDescription(),
                opportunity.getCommercialStructure(),

                opportunity.getIndicativeValue(),
                opportunity.getCurrency(),

                category.getId(),
                category.getName(),

                opportunity.getPublishedAt()
        );
    }
}
