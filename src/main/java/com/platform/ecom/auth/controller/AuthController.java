package com.platform.ecom.auth.controller;


import com.platform.ecom.website.website_api_credential.security.WebsiteApiKeyFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import com.platform.ecom.auth.dto.*;
import com.platform.ecom.auth.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    //........................register....................................
    // Customer registration
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest registerRequest,
            HttpServletRequest httpRequest) {

        Long websiteId = (Long) httpRequest.getAttribute(
                WebsiteApiKeyFilter.WEBSITE_ID_ATTRIBUTE
        );

        if (websiteId == null) {
            throw new IllegalStateException(
                    "Website API credential is required"
            );
        }

        return ResponseEntity.ok(
                authService.register(registerRequest, websiteId)
        );
    }

    // Customer login
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest loginRequest) {

        return ResponseEntity.ok(
                authService.login(loginRequest)
        );
    }

    // Get authenticated user
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                authService.getCurrentUserByEmail(
                        userDetails.getUsername()
                )
        );
    }

}
