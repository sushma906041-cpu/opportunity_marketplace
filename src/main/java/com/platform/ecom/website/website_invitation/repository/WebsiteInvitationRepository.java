package com.platform.ecom.website.website_invitation.repository;

import com.platform.ecom.website.website_invitation.entity.InvitationStatus;
import com.platform.ecom.website.website_invitation.entity.WebsiteInvitation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WebsiteInvitationRepository
                      extends JpaRepository<WebsiteInvitation  , Long> {

    Optional<WebsiteInvitation> findByTokenHash(String tokenHash);

    List<WebsiteInvitation> findAllByWebsiteId(Long websiteId);

    List<WebsiteInvitation> findAllByEmailIgnoreCase(String email);

    List<WebsiteInvitation> findAllByWebsiteIdAndStatus(
            Long websiteId,
            InvitationStatus status
    );

    boolean existsByWebsiteIdAndEmailIgnoreCaseAndStatus(
            Long websiteId,
            String email,
            InvitationStatus status
    );

}
