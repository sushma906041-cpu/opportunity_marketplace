package com.platform.ecom.website.website_invitation.dto;

import com.platform.ecom.website.website_invitation.entity.InvitationRole;
import com.platform.ecom.website.website_invitation.entity.InvitationStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class WebsiteInvitationResponse {

    private Long id;
    private Long websiteId;
    private String email;
    private InvitationRole role;
    private InvitationStatus status;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
}
