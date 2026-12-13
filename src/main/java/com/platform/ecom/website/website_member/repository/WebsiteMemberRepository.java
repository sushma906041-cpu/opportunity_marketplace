package com.platform.ecom.website.website_member.repository;

import com.platform.ecom.website.website_member.entity.MemberAccountType;
import com.platform.ecom.website.website_member.entity.WebsiteMember;
import com.platform.ecom.website.website_member.entity.WebsiteMemberStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WebsiteMemberRepository extends JpaRepository<WebsiteMember, Long> {

    List<WebsiteMember> findAllByWebsiteId(Long websiteId);

    List<WebsiteMember> findAllByWebsiteIdAndStatus(
            Long websiteId,
            WebsiteMemberStatus status
    );

    Optional<WebsiteMember> findByWebsiteIdAndAccountTypeAndAccountId(
            Long websiteId,
            MemberAccountType accountType,
            Long accountId
    );

    boolean existsByWebsiteIdAndAccountTypeAndAccountId(
            Long websiteId,
            MemberAccountType accountType,
            Long accountId
    );

    void deleteByWebsiteIdAndAccountTypeAndAccountId(
            Long websiteId,
            MemberAccountType accountType,
            Long accountId
    );

    Optional<WebsiteMember> findByWebsiteIdAndAccountTypeAndAccountIdAndStatus(
            Long websiteId,
            MemberAccountType accountType,
            Long accountId,
            WebsiteMemberStatus status
    );

    boolean existsByWebsiteIdAndAccountTypeAndAccountIdAndStatus(
            Long websiteId,
            MemberAccountType accountType,
            Long accountId,
            WebsiteMemberStatus status
    );
}
