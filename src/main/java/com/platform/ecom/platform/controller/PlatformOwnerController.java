package com.platform.ecom.platform.controller;

import com.platform.ecom.platform.dto.ChangePlatformOwnerPasswordRequest;
import com.platform.ecom.platform.dto.PlatformOwnerResponse;
import com.platform.ecom.platform.dto.UpdatePlatformOwnerRequest;
import com.platform.ecom.platform.services.PlatformOwnerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/platform/owner")
public class PlatformOwnerController {

    private final PlatformOwnerService ownerService;

    public PlatformOwnerController(
            PlatformOwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @GetMapping("/me")
    public ResponseEntity<PlatformOwnerResponse> getProfile(
            @AuthenticationPrincipal UserDetails userDetails) {

        // Temporary: resolve by authenticated email.
        // This requires the platform owner's UserDetails to be loaded
        // by the platform authentication provider.
        return ResponseEntity.ok(
                ownerService.getProfileByEmail(userDetails.getUsername())
        );
    }

    @PutMapping("/me")
    public ResponseEntity<PlatformOwnerResponse> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody UpdatePlatformOwnerRequest request) {

        return ResponseEntity.ok(
                ownerService.updateProfileByEmail(
                        userDetails.getUsername(),
                        request
                )
        );
    }

    @PutMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ChangePlatformOwnerPasswordRequest request) {

        ownerService.changePasswordByEmail(
                userDetails.getUsername(),
                request
        );

        return ResponseEntity.noContent().build();
    }
}
