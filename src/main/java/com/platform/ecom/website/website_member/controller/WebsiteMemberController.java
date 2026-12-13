package com.platform.ecom.website.website_member.controller;

import com.platform.ecom.website.website_member.dto.AddWebsiteMemberRequest;
import com.platform.ecom.website.website_member.dto.UpdateWebsiteMemberRoleRequest;
import com.platform.ecom.website.website_member.dto.WebsiteMemberResponse;
import com.platform.ecom.website.website_member.service.WebsiteMemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/websites/{websiteId}/members")
@RequiredArgsConstructor
public class WebsiteMemberController {

    private final WebsiteMemberService memberService;

    @PostMapping
    public ResponseEntity<WebsiteMemberResponse> addMember(
            @PathVariable Long websiteId,
            @Valid @RequestBody AddWebsiteMemberRequest request
    ) {
        return ResponseEntity.ok(memberService.addMember(websiteId, request));
    }

    @GetMapping
    public ResponseEntity<List<WebsiteMemberResponse>> getMembers(
            @PathVariable Long websiteId
    ) {
        return ResponseEntity.ok(memberService.getWebsiteMembers(websiteId));
    }

    @PatchMapping("/{memberId}/role")
    public ResponseEntity<WebsiteMemberResponse> updateRole(
            @PathVariable Long websiteId,
            @PathVariable Long memberId,
            @Valid @RequestBody UpdateWebsiteMemberRoleRequest request
    ) {
        return ResponseEntity.ok(
                memberService.updateMemberRole(websiteId, memberId, request)
        );
    }

    @DeleteMapping("/{memberId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long websiteId,
            @PathVariable Long memberId
    ) {
        memberService.removeMember(websiteId, memberId);
        return ResponseEntity.noContent().build();
    }

    /*
    Note: addMember is the internal membership operation. In the normal workflow, an owner should invite someone first, and the invitation acceptance process should create the membership. Also, before saving a member, the service must verify that accountId really exists in the table identified by accountType. I will add that account validation when connecting this to your existing user, owner and developer repositories.
     */

}
