package com.platform.ecom.website.website_member.dto;

import com.platform.ecom.website.website_member.entity.WebsiteMemberRole;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateWebsiteMemberRoleRequest {

    @NotNull
    private WebsiteMemberRole memberRole;
}
