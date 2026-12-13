package com.platform.ecom.website.website_member.dto;

import com.platform.ecom.website.website_member.entity.MemberAccountType;
import com.platform.ecom.website.website_member.entity.WebsiteMemberRole;
import com.platform.ecom.website.website_member.entity.WebsiteMemberStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class WebsiteMemberResponse {

    private Long id;
    private Long websiteId;
    private MemberAccountType accountType;
    private Long accountId;
    private WebsiteMemberRole memberRole;
    private WebsiteMemberStatus status;
    private LocalDateTime joinedAt;
}
