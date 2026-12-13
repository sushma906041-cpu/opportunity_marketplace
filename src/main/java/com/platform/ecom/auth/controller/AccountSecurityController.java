
package com.platform.ecom.auth.controller;



import com.platform.ecom.website.website_api_credential.security.WebsiteApiKeyFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import com.platform.ecom.auth.dto.*;
import com.platform.ecom.auth.dto.otp.APIOtpVerificationCode;
import com.platform.ecom.auth.dto.otp.EmailForOtp;
import com.platform.ecom.auth.service.EmailVerificationService;
import com.platform.ecom.auth.service.PasswordService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AccountSecurityController {

    private final EmailVerificationService emailVerificationService;
    private final PasswordService passwordService;

   //send the verification link we will send the link to email
   private Long getWebsiteId(HttpServletRequest request) {

       Long websiteId = (Long) request.getAttribute(
               WebsiteApiKeyFilter.WEBSITE_ID_ATTRIBUTE
       );

       if (websiteId == null) {
           throw new IllegalStateException(
                   "Website API credential is required"
           );
       }

       return websiteId;
   }

    // Send verification link
    @PostMapping("/send-verification")
    public ResponseEntity<ApiMessageResponse> emailVerificationRequest(
            @Valid @RequestBody ResendVerificationRequest request,
            HttpServletRequest httpRequest) {

        Long websiteId = getWebsiteId(httpRequest);

        emailVerificationService.sendVerificationLink(
                request.email(),
                websiteId
        );

        return ResponseEntity.ok(
                new ApiMessageResponse(
                        "If the account requires verification, an email will be sent"
                )
        );
    }

    // Verify using email link.
    // Website identity must be obtained from the secure token.
    @GetMapping("/verify-email")
    public ResponseEntity<ApiMessageResponse> verifyEmail(
            @RequestParam String token) {

        emailVerificationService.verifyEmail(token);

        return ResponseEntity.ok(
                new ApiMessageResponse("Email verified successfully")
        );
    }

    // Verify using OTP
    @PostMapping("/verify-otp")
    public ResponseEntity<AuthResponse> verifyEmailUsingOtp(
            @Valid @RequestBody APIOtpVerificationCode otpCode,
            HttpServletRequest httpRequest) {

        Long websiteId = getWebsiteId(httpRequest);

        AuthResponse verification =
                emailVerificationService.verifyEmailUsingOtp(
                        otpCode,
                        websiteId
                );

        return ResponseEntity.ok(verification);
    }

    // Resend verification email
    @PostMapping("/resend-verification")
    public ResponseEntity<ApiMessageResponse> resendVerification(
            @Valid @RequestBody ResendVerificationRequest request,
            HttpServletRequest httpRequest) {

        Long websiteId = getWebsiteId(httpRequest);

        emailVerificationService.resendVerificationEmail(
                request.email(),
                websiteId
        );

        return ResponseEntity.ok(
                new ApiMessageResponse(
                        "If the account requires verification, an email will be sent"
                )
        );
    }

    // Resend OTP
    @PostMapping("/resend-otp")
    public ResponseEntity<ApiMessageResponse> sendEmailOtp(
            @Valid @RequestBody ResendVerificationRequest request,
            HttpServletRequest httpRequest) {

        Long websiteId = getWebsiteId(httpRequest);

        emailVerificationService.resendVerificationOtpEmail(
                request.email(),
                websiteId
        );

        return ResponseEntity.ok(
                new ApiMessageResponse("If verification is required, an OTP will be sent")
        );
    }

    // Forgot password: global account operation
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiMessageResponse> forgotPassword(
            @Valid @RequestBody ForgetPasswordRequest request) {

        passwordService.forgotPassword(request.email());

        return ResponseEntity.ok(
                new ApiMessageResponse(
                        "If an account exists, password reset instructions will be sent"
                )
        );
    }

    // Reset password: global account operation
    @PostMapping("/reset-password")
    public ResponseEntity<ApiMessageResponse> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        passwordService.resetPassword(
                request.token(),
                request.newPassword()
        );

        return ResponseEntity.ok(
                new ApiMessageResponse("Password reset successfully")
        );
    }

    // Change password: global authenticated account
    @PostMapping("/change-password")
    public ResponseEntity<ApiMessageResponse> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication) {

        passwordService.changePassword(
                authentication.getName(),
                request.currentPassword(),
                request.newPassword()
        );

        return ResponseEntity.ok(
                new ApiMessageResponse("Password changed successfully")
        );
    }

}
