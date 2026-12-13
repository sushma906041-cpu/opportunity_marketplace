package com.platform.ecom.website.website_invitation.service;

import com.platform.ecom.website.website_invitation.dto.AcceptWebsiteInvitationRequest;
import com.platform.ecom.website.website_invitation.dto.CreateWebsiteInvitationRequest;
import com.platform.ecom.website.website_invitation.dto.WebsiteInvitationResponse;

import java.util.List;

public interface WebsiteInvitationService {

    WebsiteInvitationResponse createInvitation(
            Long websiteId,
            CreateWebsiteInvitationRequest request,
            String inviterAccountType,
            Long inviterAccountId
    );

    List<WebsiteInvitationResponse> getWebsiteInvitations(Long websiteId);

    void acceptInvitation(
            AcceptWebsiteInvitationRequest request,
            String acceptingAccountType,
            Long acceptingAccountId,
            String authenticatedEmail
    );

    void rejectInvitation(
            AcceptWebsiteInvitationRequest request,
            String authenticatedEmail
    );

    void cancelInvitation(Long websiteId, Long invitationId);
}
