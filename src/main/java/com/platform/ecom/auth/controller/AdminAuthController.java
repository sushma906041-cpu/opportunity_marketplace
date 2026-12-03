package main.java.com.platform.ecom.auth.controller;


import lombok.RequiredArgsConstructor;
import main.java.com.platform.ecom.auth.dto.AuthResponse;
import main.java.com.platform.ecom.auth.dto.LoginRequest;
import main.java.com.platform.ecom.auth.dto.RegisterRequest;
import main.java.com.platform.ecom.auth.dto.UserResponse;
import main.java.com.platform.ecom.auth.service.AuthService;
import main.java.com.platform.ecom.auth.service.StoreAdminAuthService;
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
    private final AuthService authService;
    private final StoreAdminAuthService storeAdminAuthService;

    @PreAuthorize("hasAuthority('ROLE_PLATFORM_ADMIN')")
    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerAdmin(
            @RequestBody RegisterRequest request ,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(storeAdminAuthService.registerAdmin(request , userDetails));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> loginPlatformAdmin(
            @RequestBody LoginRequest request
    ){

        return ResponseEntity.ok(storeAdminAuthService.loginAdmin(request));
    }

    //Admin creating store owner (only owner can register but he can acess tdo anything now
    @PreAuthorize("hasAuthority('ROLE_PLATFORM_ADMIN')")
    @PostMapping("/register/store-admin")
    public ResponseEntity<UserResponse> registerStoreAdmin(
            @RequestBody RegisterRequest request ,
            @AuthenticationPrincipal UserDetails userDetails
            ){

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(storeAdminAuthService.registerStoreAdmin(request , userDetails));
    }


}
