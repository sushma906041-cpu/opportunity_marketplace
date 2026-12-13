package com.platform.ecom.auth.controller.role;

import com.platform.ecom.auth.dto.permission.PermissionResponse;
import com.platform.ecom.auth.dto.permission.UpdateRolePermissionsRequest;
import com.platform.ecom.auth.dto.role.AssignUserRolesRequest;
import com.platform.ecom.auth.dto.role.CreateRoleRequest;
import com.platform.ecom.auth.dto.role.RoleResponse;
import com.platform.ecom.auth.dto.role.UpdateRoleRequest;
import com.platform.ecom.auth.service.role.RoleService;
import com.platform.ecom.website.website.access.WebsiteMemberIdentity;


import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/websites/{websiteId}")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @PostMapping("/roles")
    public ResponseEntity<RoleResponse> createRole(
            @PathVariable Long websiteId,
            @Valid @RequestBody CreateRoleRequest request,
            @AuthenticationPrincipal WebsiteMemberIdentity identity) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(roleService.createRole(
                        websiteId, request, identity
                ));
    }

    @GetMapping("/roles")
    public ResponseEntity<List<RoleResponse>> getRoles(
            @PathVariable Long websiteId,
            @AuthenticationPrincipal WebsiteMemberIdentity identity) {

        return ResponseEntity.ok(
                roleService.getWebsiteRoles(websiteId, identity)
        );
    }

    @GetMapping("/roles/{roleId}")
    public ResponseEntity<RoleResponse> getRole(
            @PathVariable Long websiteId,
            @PathVariable Long roleId,
            @AuthenticationPrincipal WebsiteMemberIdentity identity) {

        return ResponseEntity.ok(
                roleService.getRole(websiteId, roleId, identity)
        );
    }

    @PutMapping("/roles/{roleId}")
    public ResponseEntity<RoleResponse> updateRole(
            @PathVariable Long websiteId,
            @PathVariable Long roleId,
            @Valid @RequestBody UpdateRoleRequest request,
            @AuthenticationPrincipal WebsiteMemberIdentity identity) {

        return ResponseEntity.ok(
                roleService.updateRole(
                        websiteId, roleId, request, identity
                )
        );
    }

    @PutMapping("/roles/{roleId}/permissions")
    public ResponseEntity<RoleResponse> updatePermissions(
            @PathVariable Long websiteId,
            @PathVariable Long roleId,
            @Valid @RequestBody UpdateRolePermissionsRequest request,
            @AuthenticationPrincipal WebsiteMemberIdentity identity) {

        return ResponseEntity.ok(
                roleService.updatePermissions(
                        websiteId, roleId, request, identity
                )
        );
    }

    @DeleteMapping("/roles/{roleId}")
    public ResponseEntity<Void> deleteRole(
            @PathVariable Long websiteId,
            @PathVariable Long roleId,
            @AuthenticationPrincipal WebsiteMemberIdentity identity) {

        roleService.deleteRole(websiteId, roleId, identity);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/permissions")
    public ResponseEntity<List<PermissionResponse>> getPermissions(
            @PathVariable Long websiteId,
            @AuthenticationPrincipal WebsiteMemberIdentity identity) {

        return ResponseEntity.ok(
                roleService.getAvailablePermissions(websiteId, identity)
        );
    }

    @PutMapping("/users/{userId}/roles")
    public ResponseEntity<String> assignRoles(
            @PathVariable Long websiteId,
            @PathVariable Long userId,
            @Valid @RequestBody AssignUserRolesRequest request,
            @AuthenticationPrincipal WebsiteMemberIdentity identity) {

        roleService.assignRolesToUser(
                websiteId,
                userId,
                request.roleIds(),
                identity
        );

        return ResponseEntity.ok(
                "Roles assigned successfully."
        );
    }

    @DeleteMapping("/users/{userId}/roles/{roleId}")
    public ResponseEntity<Void> removeRoleFromUser(
            @PathVariable Long websiteId,
            @PathVariable Long userId,
            @PathVariable Long roleId,
            @AuthenticationPrincipal WebsiteMemberIdentity identity) {

        roleService.removeRoleFromUser(
                websiteId, userId, roleId, identity
        );

        return ResponseEntity.noContent().build();
    }
}
