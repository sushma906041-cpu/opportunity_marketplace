package main.java.com.platform.ecom.auth.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import main.java.com.platform.ecom.auth.dto.AuthResponse;
import main.java.com.platform.ecom.auth.dto.LoginRequest;
import main.java.com.platform.ecom.auth.dto.UserResponse;
import main.java.com.platform.ecom.auth.service.StoreAdminAuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/store-admin/auth")
@RequiredArgsConstructor
//
public class StoreAdminAuthController {
    private final StoreAdminAuthService storeAdminAuthService;



    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest loginRequest) {

        System.out.println("started login . ");
        return ResponseEntity.ok(
                storeAdminAuthService.login(loginRequest)
        );
    }

    // Get authenticated user
    @PreAuthorize("hasAuthority('ROLE_STORE_ADMIN')")
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                storeAdminAuthService.getCurrentUserByEmail(
                        userDetails.getUsername()
                )
        );
    }

    @PatchMapping("/update")
    public void updateprofile(){

    }
}
