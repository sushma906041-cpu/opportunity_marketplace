package com.platform.ecom.website.website_member.service;

import com.platform.ecom.website.website_member.dto.AddWebsiteMemberRequest;
import com.platform.ecom.website.website_member.dto.UpdateWebsiteMemberRoleRequest;
import com.platform.ecom.website.website_member.dto.WebsiteMemberResponse;

import java.util.List;

public interface WebsiteMemberService{

    WebsiteMemberResponse addMember(
            Long websiteId,
            AddWebsiteMemberRequest request
    );

    List<WebsiteMemberResponse> getWebsiteMembers(Long websiteId);

    WebsiteMemberResponse updateMemberRole(
            Long websiteId,
            Long memberId,
            UpdateWebsiteMemberRoleRequest request
    );

    void removeMember(Long websiteId, Long memberId);
}
