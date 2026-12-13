package com.platform.ecom.auth.service.permission;

import com.platform.ecom.auth.repository.role.RoleRepository;
import com.platform.ecom.website.website.access.WebsiteUserIdentity;
import com.platform.ecom.website.website.entity.WebsiteStatus;
import com.platform.ecom.website.website.repository.WebsiteRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service("websitePermission")
public class WebsitePermissionService {

    private final RoleRepository roleRepository;
    private final WebsiteRepository websiteRepository;

    public WebsitePermissionService(
            RoleRepository roleRepository,
            WebsiteRepository websiteRepository) {

        this.roleRepository = roleRepository;
        this.websiteRepository = websiteRepository;
    }

    /**
     * Used by @PreAuthorize.
     * Returns false when the identity or permission is invalid.
     */
    public boolean hasPermission(
            Long websiteId,
            Authentication authentication,
            String permissionKey) {

        if (websiteId == null ||
                authentication == null ||
                !authentication.isAuthenticated() ||
                authentication.getPrincipal() == null ||
                permissionKey == null ||
                permissionKey.isBlank()) {
            return false;
        }

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof WebsiteUserIdentity identity)) {
            return false;
        }

        Long userId = identity.getUserId();

        if (userId == null) {
            return false;
        }

        boolean activeWebsite =
                websiteRepository.existsByIdAndStatus(
                        websiteId,
                        WebsiteStatus.ACTIVE
                );

        if (!activeWebsite) {
            return false;
        }

        return roleRepository.userHasWebsitePermission(
                userId,
                websiteId,
                permissionKey
        );
    }

    /**
     * Use when checking permission directly in a service.
     */
    public void requirePermission(
            Long websiteId,
            Long userId,
            String permissionKey) {

        if (websiteId == null || userId == null ||
                permissionKey == null || permissionKey.isBlank()) {
            throw new AccessDeniedException(
                    "Invalid website permission request."
            );
        }

        boolean activeWebsite =
                websiteRepository.existsByIdAndStatus(
                        websiteId,
                        WebsiteStatus.ACTIVE
                );

        if (!activeWebsite) {
            throw new AccessDeniedException(
                    "Website is not active or does not exist."
            );
        }

        boolean allowed =
                roleRepository.userHasWebsitePermission(
                        userId,
                        websiteId,
                        permissionKey
                );

        if (!allowed) {
            throw new AccessDeniedException(
                    "You do not have permission: " + permissionKey
            );
        }
    }
}
