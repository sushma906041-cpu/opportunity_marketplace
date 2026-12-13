package com.platform.ecom.website.website_invitation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AcceptWebsiteInvitationRequest {

    @NotBlank
    private String token;
}
