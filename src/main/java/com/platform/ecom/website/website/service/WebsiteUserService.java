package com.platform.ecom.website.website.service;

import com.platform.ecom.auth.entity.User;
import com.platform.ecom.website.website.entity.Website;
import com.platform.ecom.website.website.entity.WebsiteUser;
import com.platform.ecom.website.website.repository.WebsiteUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class WebsiteUserService {

    private final WebsiteUserRepository websiteUserRepository;

    public WebsiteUserService(
            WebsiteUserRepository websiteUserRepository
    ) {
        this.websiteUserRepository = websiteUserRepository;
    }

    @Transactional
    public WebsiteUser createMembershipIfAbsent(
            Website website,
            User user
    ) {

        Optional<WebsiteUser> existing =
                websiteUserRepository.findByWebsite_IdAndUser_Id(
                        website.getId(),
                        user.getId()
                );

        if (existing.isPresent()) {
            return existing.get();
        }

        WebsiteUser websiteUser = new WebsiteUser(website, user);

        return websiteUserRepository.save(websiteUser);
    }

    @Transactional(readOnly = true)
    public Optional<WebsiteUser> findMembership(
            Long websiteId,
            Long userId
    ) {
        return websiteUserRepository.findByWebsite_IdAndUser_Id(
                websiteId,
                userId
        );
    }

    @Transactional(readOnly = true)
    public boolean membershipExists(
            Long websiteId,
            Long userId
    ) {
        return websiteUserRepository.existsByWebsite_IdAndUser_Id(
                websiteId,
                userId
        );
    }
}
