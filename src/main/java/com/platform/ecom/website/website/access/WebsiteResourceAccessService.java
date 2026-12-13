package com.platform.ecom.website.website.access;

import com.platform.ecom.auth.service.permission.WebsitePermissionService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class WebsiteResourceAccessService {

    private final WebsitePermissionService permissionService;

    public WebsiteResourceAccessService(
            WebsitePermissionService permissionService) {
        this.permissionService = permissionService;
    }

    public void requireOwnOrManagePermission(
            Long websiteId,
            Long userId,
            Long resourceOwnerId,
            String managePermission,
            String ownPermission) {

        if (userId == null || resourceOwnerId == null) {
            throw new AccessDeniedException(
                    "Invalid resource ownership information."
            );
        }

        // Full management permission allows access to any resource.
        try {
            permissionService.requirePermission(
                    websiteId, userId, managePermission
            );
            return;
        } catch (AccessDeniedException ignored) {
            // Continue with the ownership-specific check.
        }

        // Otherwise, the user must own the resource
        // and have the corresponding own-resource permission.
        if (!userId.equals(resourceOwnerId)) {
            throw new AccessDeniedException(
                    "You cannot access another user's resource."
            );
        }

        permissionService.requirePermission(
                websiteId, userId, ownPermission
        );
    }
}
