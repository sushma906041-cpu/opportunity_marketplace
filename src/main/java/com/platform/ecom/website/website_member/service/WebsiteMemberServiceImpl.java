package com.platform.ecom.website.website_member.service;



import com.platform.ecom.website.website.entity.Website;
import com.platform.ecom.website.website.repository.WebsiteRepository;
import com.platform.ecom.website.website_member.dto.AddWebsiteMemberRequest;
import com.platform.ecom.website.website_member.dto.UpdateWebsiteMemberRoleRequest;
import com.platform.ecom.website.website_member.dto.WebsiteMemberResponse;
import com.platform.ecom.website.website_member.entity.WebsiteMember;
import com.platform.ecom.website.website_member.entity.WebsiteMemberStatus;
import com.platform.ecom.website.website_member.repository.WebsiteMemberRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class WebsiteMemberServiceImpl implements WebsiteMemberService{

    private final WebsiteMemberRepository memberRepository;
    private final WebsiteRepository websiteRepository;

    @Override
    public WebsiteMemberResponse addMember(
            Long websiteId,
            AddWebsiteMemberRequest request
    ) {
        Website website = findWebsite(websiteId);

        if (memberRepository.existsByWebsiteIdAndAccountTypeAndAccountId(
                websiteId, request.getAccountType(), request.getAccountId())) {
            throw new RuntimeException("Account is already a member");
        }

        WebsiteMember member = WebsiteMember.builder()
                .website(website)
                .accountType(request.getAccountType())
                .accountId(request.getAccountId())
                .memberRole(request.getMemberRole())
                .status(WebsiteMemberStatus.ACTIVE)
                .build();

        return toResponse(memberRepository.save(member));
    }

    @Override
    @Transactional(readOnly = true)
    public List<WebsiteMemberResponse> getWebsiteMembers(Long websiteId) {
        return memberRepository.findAllByWebsiteId(websiteId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    public WebsiteMemberResponse updateMemberRole(
            Long websiteId,
            Long memberId,
            UpdateWebsiteMemberRoleRequest request
    ) {
        WebsiteMember member = findMember(websiteId, memberId);

        member.setMemberRole(request.getMemberRole());

        return toResponse(memberRepository.save(member));
    }

    @Override
    public void removeMember(Long websiteId, Long memberId) {
        WebsiteMember member = findMember(websiteId, memberId);

        // Preserve history rather than physically deleting membership.
        member.setStatus(WebsiteMemberStatus.REMOVED);
        memberRepository.save(member);
    }

    private Website findWebsite(Long id) {
        return websiteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Website not found"));
    }

    private WebsiteMember findMember(Long websiteId, Long memberId) {
        return memberRepository.findById(memberId)
                .filter(m -> m.getWebsite().getId().equals(websiteId))
                .orElseThrow(() -> new RuntimeException("Member not found"));
    }

    private WebsiteMemberResponse toResponse(WebsiteMember member) {
        return WebsiteMemberResponse.builder()
                .id(member.getId())
                .websiteId(member.getWebsite().getId())
                .accountType(member.getAccountType())
                .accountId(member.getAccountId())
                .memberRole(member.getMemberRole())
                .status(member.getStatus())
                .joinedAt(member.getJoinedAt())
                .build();
    }
}
