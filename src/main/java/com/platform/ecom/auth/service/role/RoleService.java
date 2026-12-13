package com.platform.ecom.auth.service.role;

import com.platform.ecom.auth.dto.permission.PermissionResponse;
import com.platform.ecom.auth.dto.permission.UpdateRolePermissionsRequest;
import com.platform.ecom.auth.dto.role.CreateRoleRequest;
import com.platform.ecom.auth.dto.role.RoleResponse;
import com.platform.ecom.auth.dto.role.UpdateRoleRequest;
import com.platform.ecom.auth.entity.Permission;
import com.platform.ecom.auth.entity.Role;
import com.platform.ecom.auth.entity.User;


import com.platform.ecom.auth.repository.UserRepository;

import com.platform.ecom.auth.repository.permission.PermissionRepository;
import com.platform.ecom.auth.repository.role.RoleRepository;
import com.platform.ecom.website.website.entity.Website;
import com.platform.ecom.website.website.repository.WebsiteRepository;

import com.platform.ecom.website.website.access.WebsiteAccessService;
import com.platform.ecom.website.website.access.WebsiteMemberIdentity;


import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final WebsiteRepository websiteRepository;
    private final WebsiteAccessService websiteAccessService;

    public RoleService(
            RoleRepository roleRepository,
            PermissionRepository permissionRepository,
            UserRepository userRepository,
            WebsiteRepository websiteRepository,
            WebsiteAccessService websiteAccessService) {

        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
        this.websiteRepository = websiteRepository;
        this.websiteAccessService = websiteAccessService;
    }

    // CREATE ROLE
    @Transactional
    public RoleResponse createRole(
            Long websiteId,
            CreateRoleRequest request,
            WebsiteMemberIdentity identity) {

        websiteAccessService.validateActiveMember(
                websiteId, identity
        );

        String code = normalizeCode(request.roleCode());

        if (roleRepository.existsByWebsiteIdAndRoleCode(
                websiteId, code)) {
            throw new IllegalArgumentException(
                    "This role code already exists for this website."
            );
        }

        Website website = websiteRepository.findById(websiteId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Website not found.")
                );

        Role role = new Role();
        role.setWebsite(website);
        role.setName(request.name().trim());
        role.setRoleCode(code);
        role.setDescription(request.description());
        role.setEnabled(true);
        role.setSystemRole(false);

        role.setPermissions(
                resolvePermissions(request.permissionIds())
        );

        return toResponse(roleRepository.save(role));
    }

    // GET ALL ROLES FOR WEBSITE
    @Transactional(readOnly = true)
    public List<RoleResponse> getWebsiteRoles(
            Long websiteId,
            WebsiteMemberIdentity identity) {

        websiteAccessService.validateActiveMember(
                websiteId, identity
        );

        return roleRepository
                .findAllByWebsiteIdOrderByCreatedAtDesc(websiteId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // GET ONE ROLE
    @Transactional(readOnly = true)
    public RoleResponse getRole(
            Long websiteId,
            Long roleId,
            WebsiteMemberIdentity identity) {

        websiteAccessService.validateActiveMember(
                websiteId, identity
        );

        return toResponse(findRole(websiteId, roleId));
    }

    // UPDATE ROLE
    @Transactional
    public RoleResponse updateRole(
            Long websiteId,
            Long roleId,
            UpdateRoleRequest request,
            WebsiteMemberIdentity identity) {

        websiteAccessService.validateActiveMember(
                websiteId, identity
        );

        Role role = findRole(websiteId, roleId);

        String code = normalizeCode(request.roleCode());

        if (roleRepository.existsByWebsiteIdAndRoleCodeAndIdNot(
                websiteId, code, roleId)) {
            throw new IllegalArgumentException(
                    "This role code is already used by another role."
            );
        }

        if (role.isSystemRole() &&
                !role.getRoleCode().equals(code)) {
            throw new IllegalArgumentException(
                    "The code of a system role cannot be changed."
            );
        }

        role.setName(request.name().trim());
        role.setRoleCode(code);
        role.setDescription(request.description());

        if (request.enabled() != null) {
            role.setEnabled(request.enabled());
        }

        return toResponse(roleRepository.save(role));
    }

    // REPLACE ROLE PERMISSIONS
    @Transactional
    public RoleResponse updatePermissions(
            Long websiteId,
            Long roleId,
            UpdateRolePermissionsRequest request,
            WebsiteMemberIdentity identity) {

        websiteAccessService.validateActiveMember(
                websiteId, identity
        );

        Role role = findRole(websiteId, roleId);

        role.setPermissions(
                resolvePermissions(request.permissionIds())
        );

        return toResponse(roleRepository.save(role));
    }

    // DELETE ROLE
    @Transactional
    public void deleteRole(
            Long websiteId,
            Long roleId,
            WebsiteMemberIdentity identity) {

        websiteAccessService.validateActiveMember(
                websiteId, identity
        );

        Role role = findRole(websiteId, roleId);

        if (role.isSystemRole()) {
            throw new IllegalArgumentException(
                    "System roles cannot be deleted."
            );
        }

        long assignedUsers =
                roleRepository.countUsersAssignedToRole(roleId);

        if (assignedUsers > 0) {
            throw new IllegalStateException(
                    "This role is assigned to users. Remove their assignments before deleting it."
            );
        }

        roleRepository.delete(role);
    }

    // GET GLOBAL PERMISSION CATALOG
    @Transactional(readOnly = true)
    public List<PermissionResponse> getAvailablePermissions(
            Long websiteId,
            WebsiteMemberIdentity identity) {

        websiteAccessService.validateActiveMember(
                websiteId, identity
        );

        return permissionRepository
                .findAllByOrderByModuleAscPermissionKeyAsc()
                .stream()
                .map(this::toPermissionResponse)
                .toList();
    }

    // ASSIGN MULTIPLE WEBSITE ROLES TO A USER
    @Transactional
    public RoleResponse assignSingleRoleToUser(
            Long websiteId,
            Long userId,
            Long roleId,
            WebsiteMemberIdentity identity) {

        websiteAccessService.validateActiveMember(
                websiteId, identity
        );

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found.")
                );

        Role role = findRole(websiteId, roleId);

        if (!role.isEnabled()) {
            throw new IllegalArgumentException(
                    "Cannot assign a disabled role."
            );
        }

        user.addRole(role);

        userRepository.save(user);

        return toResponse(role);
    }

    @Transactional
    public void assignRolesToUser(
            Long websiteId,
            Long userId,
            Set<Long> roleIds,
            WebsiteMemberIdentity identity) {

        websiteAccessService.validateActiveMember(
                websiteId, identity
        );

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found.")
                );

        if (roleIds == null || roleIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one role ID is required."
            );
        }

        List<Role> roles = roleRepository.findAllById(roleIds);

        if (roles.size() != roleIds.size()) {
            throw new EntityNotFoundException(
                    "One or more roles were not found."
            );
        }

        for (Role role : roles) {

            if (!role.getWebsite().getId().equals(websiteId)) {
                throw new IllegalArgumentException(
                        "A role belongs to another website."
                );
            }

            if (!role.isEnabled()) {
                throw new IllegalArgumentException(
                        "Disabled roles cannot be assigned."
                );
            }

            user.addRole(role);
        }

        userRepository.save(user);
    }

    // REMOVE ONE ROLE FROM USER
    @Transactional
    public void removeRoleFromUser(
            Long websiteId,
            Long userId,
            Long roleId,
            WebsiteMemberIdentity identity) {

        websiteAccessService.validateActiveMember(
                websiteId, identity
        );

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found.")
                );

        Role role = findRole(websiteId, roleId);

        user.removeRole(role);

        userRepository.save(user);
    }

    private Role findRole(Long websiteId, Long roleId) {
        return roleRepository.findByIdAndWebsiteId(
                roleId, websiteId
        ).orElseThrow(() ->
                new EntityNotFoundException(
                        "Role not found for this website."
                )
        );
    }

    private Set<Permission> resolvePermissions(
            Set<Long> permissionIds) {

        if (permissionIds == null || permissionIds.isEmpty()) {
            return new HashSet<>();
        }

        List<Permission> permissions =
                permissionRepository.findAllById(permissionIds);

        if (permissions.size() != permissionIds.size()) {
            throw new EntityNotFoundException(
                    "One or more permissions do not exist."
            );
        }

        return new HashSet<>(permissions);
    }

    private String normalizeCode(String roleCode) {

        if (roleCode == null || roleCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Role code is required."
            );
        }

        String code = roleCode.trim()
                .toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9_]", "_");

        if (!code.matches("[A-Z][A-Z0-9_]{0,49}")) {
            throw new IllegalArgumentException(
                    "Invalid role code."
            );
        }

        return code;
    }

    private RoleResponse toResponse(Role role) {

        Set<PermissionResponse> permissions =
                role.getPermissions().stream()
                        .map(this::toPermissionResponse)
                        .collect(Collectors.toSet());

        return new RoleResponse(
                role.getId(),
                role.getWebsite().getId(),
                role.getName(),
                role.getRoleCode(),
                role.getDescription(),
                role.isEnabled(),
                role.isSystemRole(),
                permissions,
                role.getCreatedAt(),
                role.getUpdatedAt()
        );
    }

    private PermissionResponse toPermissionResponse(
            Permission permission) {

        return new PermissionResponse(
                permission.getId(),
                permission.getPermissionKey(),
                permission.getDescription(),
                permission.getModule()
        );
    }
}
