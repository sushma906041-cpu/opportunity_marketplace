package com.platform.ecom.website.website.access;

import com.platform.ecom.website.website_member.entity.MemberAccountType;
import com.platform.ecom.website.website_member.entity.WebsiteMember;
import com.platform.ecom.website.website_member.entity.WebsiteMemberStatus;
import com.platform.ecom.website.website_member.repository.WebsiteMemberRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class WebsiteAccessService {

    private final WebsiteMemberRepository memberRepository;

    public WebsiteAccessService(
            WebsiteMemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public WebsiteMember validateActiveMember(
            Long websiteId,
            Long accountId,
            MemberAccountType accountType) {

        if (websiteId == null || accountId == null ||
                accountType == null) {
            throw new AccessDeniedException(
                    "Invalid website member identity."
            );
        }

        return memberRepository
                .findByWebsiteIdAndAccountTypeAndAccountIdAndStatus(
                        websiteId,
                        accountType,
                        accountId,
                        WebsiteMemberStatus.ACTIVE
                )
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "You are not an active member of this website."
                        )
                );
    }

    public void validateActiveMember(
            Long websiteId,
            WebsiteMemberIdentity identity) {

        if (identity == null) {
            throw new AccessDeniedException(
                    "Authentication is required."
            );
        }

        validateActiveMember(
                websiteId,
                identity.getAccountId(),
                identity.getAccountType()
        );
    }

    public void validateActiveMember(
            Long websiteId,
            Long accountId,
            String accountType) {

        MemberAccountType type;

        try {
            type = MemberAccountType.valueOf(accountType);
        } catch (Exception ex) {
            throw new AccessDeniedException(
                    "Unsupported account type."
            );
        }

        validateActiveMember(websiteId, accountId, type);
    }
}
