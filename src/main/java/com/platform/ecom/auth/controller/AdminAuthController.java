package com.platform.ecom.auth.controller;


import com.platform.ecom.auth.dto.*;
import com.platform.ecom.auth.service.AdminAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    @PreAuthorize("hasAuthority('ROLE_PLATFORM_ADMIN')")
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> registerAdmin(
            @RequestBody RegisterRequest request ,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminAuthService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> loginPlatformAdmin(
         @Valid @RequestBody LoginRequest request
    ){

        return ResponseEntity.ok(adminAuthService.login(request));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping("/register/staff")
    public ResponseEntity<UserResponse> registerStaff(
            @Valid @RequestBody RegisterRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminAuthService.registerStaff(request));
    }


}
