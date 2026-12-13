package com.platform.ecom.website.website.access;

import com.platform.ecom.website.website_member.entity.MemberAccountType;

public interface WebsiteMemberIdentity {

    Long getAccountId();

    MemberAccountType getAccountType();
}
