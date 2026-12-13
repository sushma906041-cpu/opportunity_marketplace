package com.platform.ecom.auth.controller.user;

import com.platform.ecom.auth.service.UserManagement.UserManagementService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class UserController {

    private final UserManagementService userManagementService;

    public UserController(
            UserManagementService userManagementService) {
        this.userManagementService = userManagementService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('user.create')")
    @ResponseStatus(HttpStatus.CREATED)
    public UserManagementService.UserResponse createUser(
            @RequestBody UserManagementService.CreateUserRequest request) {
        return userManagementService.createUser(request);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('user.view')")
    public List<UserManagementService.UserResponse> getAllUsers() {
        return userManagementService.getAllUsers();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('user.view')")
    public UserManagementService.UserResponse getUser(
            @PathVariable Long id) {
        return userManagementService.getUserById(id);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('user.update')")
    public UserManagementService.UserResponse updateUser(
            @PathVariable Long id,
            @RequestBody UserManagementService.UpdateUserRequest request) {
        return userManagementService.updateUser(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('user.deactivate')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateUser(@PathVariable Long id) {
        userManagementService.deactivateUser(id);
    }
}


