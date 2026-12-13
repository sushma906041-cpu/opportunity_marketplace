package com.platform.ecom.website.website_invitation.controller;

import com.platform.ecom.website.website_invitation.dto.*;
import com.platform.ecom.website.website_invitation.service.WebsiteInvitationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class WebsiteInvitationController {

    private final WebsiteInvitationService invitationService;

    @PostMapping("/api/v1/websites/{websiteId}/invitations")
    public ResponseEntity<WebsiteInvitationResponse> createInvitation(
            @PathVariable Long websiteId,
            @Valid @RequestBody CreateWebsiteInvitationRequest request,
            @RequestParam String inviterAccountType,
            @RequestParam Long inviterAccountId
    ) {
        return ResponseEntity.ok(
                invitationService.createInvitation(
                        websiteId,
                        request,
                        inviterAccountType,
                        inviterAccountId
                )
        );
    }

    @GetMapping("/api/v1/websites/{websiteId}/invitations")
    public ResponseEntity<List<WebsiteInvitationResponse>> getInvitations(
            @PathVariable Long websiteId
    ) {
        return ResponseEntity.ok(
                invitationService.getWebsiteInvitations(websiteId)
        );
    }

    @PostMapping("/api/v1/website-invitations/accept")
    public ResponseEntity<String> acceptInvitation(
            @Valid @RequestBody AcceptWebsiteInvitationRequest request,
            @RequestParam String accountType,
            @RequestParam Long accountId,
            @RequestParam String authenticatedEmail
    ) {
        invitationService.acceptInvitation(
                request, accountType, accountId, authenticatedEmail
        );
        return ResponseEntity.ok("Invitation accepted");
    }

    @PostMapping("/api/v1/website-invitations/reject")
    public ResponseEntity<String> rejectInvitation(
            @Valid @RequestBody AcceptWebsiteInvitationRequest request,
            @RequestParam String authenticatedEmail
    ) {
        invitationService.rejectInvitation(request, authenticatedEmail);
        return ResponseEntity.ok("Invitation rejected");
    }

    @DeleteMapping("/api/v1/websites/{websiteId}/invitations/{invitationId}")
    public ResponseEntity<Void> cancelInvitation(
            @PathVariable Long websiteId,
            @PathVariable Long invitationId
    ) {
        invitationService.cancelInvitation(websiteId, invitationId);
        return ResponseEntity.noContent().build();
    }
}
