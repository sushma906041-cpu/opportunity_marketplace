package com.platform.ecom.website_developer.controller;

import com.platform.ecom.auth.dto.ApiMessageResponse;
import com.platform.ecom.auth.dto.AuthResponse;
import com.platform.ecom.auth.dto.otp.APIOtpVerificationCode;
import com.platform.ecom.platform.dto.PlatformOtpResponse;
import com.platform.ecom.platform.dto.auth.PlatformLoginRequest;
import com.platform.ecom.platform.dto.auth.PlatformMeResponse;
import com.platform.ecom.platform.dto.auth.PlatformRegisterRequest;
import com.platform.ecom.platformAuth.dto.APIOPTOwnerVerificationCode;
import com.platform.ecom.platformAuth.dto.OwnerAuthResponse;
import com.platform.ecom.platformAuth.service.developer.DeveloperEmailVerificationService;
import com.platform.ecom.website_developer.service.WebsiteDeveloperAuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/website-developers/auth")
public class WebsiteDeveloperAuthController {

    private final WebsiteDeveloperAuthService authService;
    private final DeveloperEmailVerificationService emailVerificationService;

    public WebsiteDeveloperAuthController(WebsiteDeveloperAuthService authService, DeveloperEmailVerificationService emailVerificationService) {
        this.authService = authService;
        this.emailVerificationService = emailVerificationService;
    }

    // Register a platform account.
    // Must be protected by bootstrap or platform-owner authorization.
    @PostMapping("/register")
    public ResponseEntity<PlatformOtpResponse> register(
            @Valid @RequestBody PlatformRegisterRequest request) {

        return ResponseEntity.ok(authService.register(request));
    }

    // Validate email and password, then send OTP.
    @PostMapping("/login")
    public ResponseEntity<PlatformOtpResponse> login(
            @Valid @RequestBody PlatformLoginRequest request) {

        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/verify-email")
    public ResponseEntity<ApiMessageResponse> verifyEmail(
            @RequestParam String token) {

        emailVerificationService.verifyEmail(token);

        return ResponseEntity.ok(
                new ApiMessageResponse("Email verified successfully")
        );
    }


    // 4. Verify using OTP
    @PostMapping("/verify-otp")
    public ResponseEntity<OwnerAuthResponse> verifyEmailUsingOtp(
            @RequestBody APIOPTOwnerVerificationCode otpCode) {

        OwnerAuthResponse verification =emailVerificationService.verifyEmailUsingOtp(otpCode);

        return ResponseEntity.ok(
                verification
        );
    }

    // Get currently authenticated platform account.
    @GetMapping("/me")
    public ResponseEntity<PlatformMeResponse> getCurrentUser(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                authService.getCurrentUserByEmail(userDetails.getUsername())
        );
    }
}
