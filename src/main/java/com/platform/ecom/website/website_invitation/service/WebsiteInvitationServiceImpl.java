package com.platform.ecom.website.website_invitation.service;

import com.platform.ecom.website.website.entity.Website;
import com.platform.ecom.website.website.repository.WebsiteRepository;
import com.platform.ecom.website.website_invitation.dto.AcceptWebsiteInvitationRequest;
import com.platform.ecom.website.website_invitation.dto.CreateWebsiteInvitationRequest;
import com.platform.ecom.website.website_invitation.dto.WebsiteInvitationResponse;
import com.platform.ecom.website.website_invitation.entity.InvitationStatus;
import com.platform.ecom.website.website_invitation.entity.WebsiteInvitation;
import com.platform.ecom.website.website_invitation.repository.WebsiteInvitationRepository;
import com.platform.ecom.website.website_member.entity.MemberAccountType;
import com.platform.ecom.website.website_member.entity.WebsiteMember;
import com.platform.ecom.website.website_member.entity.WebsiteMemberRole;
import com.platform.ecom.website.website_member.entity.WebsiteMemberStatus;
import com.platform.ecom.website.website_member.repository.WebsiteMemberRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
@Transactional
public class WebsiteInvitationServiceImpl  implements WebsiteInvitationService {

    private final WebsiteInvitationRepository invitationRepository;
    private final WebsiteRepository websiteRepository;
    private final WebsiteMemberRepository memberRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public WebsiteInvitationResponse createInvitation(
            Long websiteId,
            CreateWebsiteInvitationRequest request,
            String inviterAccountType,
            Long inviterAccountId
    ) {
        Website website = findWebsite(websiteId);

        String email = request.getEmail().trim().toLowerCase();

        if (invitationRepository
                .existsByWebsiteIdAndEmailIgnoreCaseAndStatus(
                        websiteId, email, InvitationStatus.PENDING)) {
            throw new RuntimeException("A pending invitation already exists");
        }

        String rawToken = generateToken();

        WebsiteInvitation invitation = WebsiteInvitation.builder()
                .website(website)
                .email(email)
                .role(request.getRole())
                .invitedAccountType(request.getInvitedAccountType())
                .tokenHash(hashToken(rawToken))
                .status(InvitationStatus.PENDING)
                .expiresAt(LocalDateTime.now().plusDays(7))
                .invitedByAccountType(
                        MemberAccountType.valueOf(inviterAccountType)
                )
                .invitedByAccountId(inviterAccountId)
                .build();

        WebsiteInvitation saved =
                invitationRepository.save(invitation);

        // TODO: Send rawToken through your email service.
        // Return it only through a separate one-time email delivery flow.
        // Never save or log the raw token.

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WebsiteInvitationResponse> getWebsiteInvitations(
            Long websiteId
    ) {
        return invitationRepository.findAllByWebsiteId(websiteId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    public void acceptInvitation(
            AcceptWebsiteInvitationRequest request,
            String acceptingAccountType,
            Long acceptingAccountId,
            String authenticatedEmail
    ) {
        WebsiteInvitation invitation = findByToken(request.getToken());

        validatePendingAndNotExpired(invitation);

        if (!invitation.getEmail().equalsIgnoreCase(authenticatedEmail)) {
            throw new RuntimeException(
                    "Invitation email does not match authenticated account"
            );
        }

        MemberAccountType accountType =
                MemberAccountType.valueOf(acceptingAccountType);

        if (invitation.getInvitedAccountType() != null
                && invitation.getInvitedAccountType() != accountType) {
            throw new RuntimeException("Account type does not match invitation");
        }

        if (memberRepository.existsByWebsiteIdAndAccountTypeAndAccountId(
                invitation.getWebsite().getId(),
                accountType,
                acceptingAccountId
        )) {
            throw new RuntimeException("Account is already a website member");
        }

        WebsiteMemberRole memberRole =
                WebsiteMemberRole.valueOf(invitation.getRole().name());

        WebsiteMember member = WebsiteMember.builder()
                .website(invitation.getWebsite())
                .accountType(accountType)
                .accountId(acceptingAccountId)
                .memberRole(memberRole)
                .status(WebsiteMemberStatus.ACTIVE)
                .build();

        memberRepository.save(member);

        invitation.setStatus(InvitationStatus.ACCEPTED);
        invitation.setAcceptedAt(LocalDateTime.now());

        invitationRepository.save(invitation);
    }

    @Override
    public void rejectInvitation(
            AcceptWebsiteInvitationRequest request,
            String authenticatedEmail
    ) {
        WebsiteInvitation invitation = findByToken(request.getToken());

        validatePendingAndNotExpired(invitation);

        if (!invitation.getEmail().equalsIgnoreCase(authenticatedEmail)) {
            throw new RuntimeException("Invitation email mismatch");
        }

        invitation.setStatus(InvitationStatus.REJECTED);
        invitationRepository.save(invitation);
    }

    @Override
    public void cancelInvitation(Long websiteId, Long invitationId) {
        WebsiteInvitation invitation = invitationRepository
                .findById(invitationId)
                .filter(i -> i.getWebsite().getId().equals(websiteId))
                .orElseThrow(() ->
                        new RuntimeException("Invitation not found"));

        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new RuntimeException("Only pending invitations can be cancelled");
        }

        invitation.setStatus(InvitationStatus.CANCELLED);
        invitationRepository.save(invitation);
    }

    private Website findWebsite(Long websiteId) {
        return websiteRepository.findById(websiteId)
                .orElseThrow(() -> new RuntimeException("Website not found"));
    }

    private WebsiteInvitation findByToken(String rawToken) {
        return invitationRepository.findByTokenHash(hashToken(rawToken))
                .orElseThrow(() ->
                        new RuntimeException("Invalid invitation token"));
    }

    private void validatePendingAndNotExpired(
            WebsiteInvitation invitation
    ) {
        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new RuntimeException("Invitation is no longer pending");
        }

        if (invitation.getExpiresAt().isBefore(LocalDateTime.now())) {
            invitation.setStatus(InvitationStatus.EXPIRED);
            invitationRepository.save(invitation);
            throw new RuntimeException("Invitation has expired");
        }
    }

    private String generateToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new IllegalStateException("Could not hash invitation token", e);
        }
    }

    private WebsiteInvitationResponse toResponse(
            WebsiteInvitation invitation
    ) {
        return WebsiteInvitationResponse.builder()
                .id(invitation.getId())
                .websiteId(invitation.getWebsite().getId())
                .email(invitation.getEmail())
                .role(invitation.getRole())
                .status(invitation.getStatus())
                .expiresAt(invitation.getExpiresAt())
                .createdAt(invitation.getCreatedAt())
                .build();
    }
}
