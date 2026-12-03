
package main.java.com.platform.ecom.auth.controller;



import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import main.java.com.platform.ecom.auth.dto.*;
import main.java.com.platform.ecom.auth.dto.otp.APIOtpVerificationCode;
import main.java.com.platform.ecom.auth.dto.otp.EmailForOtp;
import main.java.com.platform.ecom.auth.service.EmailVerificationService;
import main.java.com.platform.ecom.auth.service.PasswordService;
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
    @PostMapping("/send-verification")
    public ResponseEntity<ApiMessageResponse> EmailVerificationRequest(
       @Valid @RequestBody ResendVerificationRequest request
    ){

        emailVerificationService.sendVerificationLink(request.getEmail());
       return ResponseEntity.ok(
               new ApiMessageResponse(
                       "If the account requires verification, an email will be sent"
               )
       );
    }



    //send the verification code
   //    @PostMapping("/send-otp")



    // 3. Verify using email link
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
    public ResponseEntity<AuthResponse> verifyEmailUsingOtp(
            @RequestBody APIOtpVerificationCode otpCode) {

        AuthResponse verification =emailVerificationService.verifyEmailUsingOtp(otpCode);

        return ResponseEntity.ok(
                verification
        );
    }


    // 2. Resend verification email
    @PostMapping("/resend-verification")
    public ResponseEntity<ApiMessageResponse> resendVerification(
            @Valid @RequestBody ResendVerificationRequest request) {

        emailVerificationService.resendVerificationEmail(
                request.getEmail()
        );

        return ResponseEntity.ok(
                new ApiMessageResponse(
                        "If the account requires verification, an email will be sent"
                )
        );
    }

    //Resend the verification otp
    @PostMapping("/resend-otp")
    public ResponseEntity<ApiMessageResponse> sendEmailOtp(
            @RequestBody ResendVerificationRequest request) {

        emailVerificationService.resendVerificationOtpEmail(
                request.getEmail()
        );

        return ResponseEntity.ok(
                new ApiMessageResponse("OTP sent successfully")
        );

    }

    // 3. Forgot password
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiMessageResponse> forgotPassword(
            @Valid @RequestBody ForgetPasswordRequest request) {

        passwordService.forgotPassword(request.getEmail());

        return ResponseEntity.ok(
                new ApiMessageResponse(
                        "If an account exists, password reset instructions will be sent"
                )
        );
    }

    // 4. Reset password
    @PostMapping("/reset-password")
    public ResponseEntity<ApiMessageResponse> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        passwordService.resetPassword(
                request.getToken(),
                request.getNewPassword()
        );

        return ResponseEntity.ok(
                new ApiMessageResponse("Password reset successfully")
        );
    }

    // 5. Change password using link
    @PostMapping("/change-password")
    public ResponseEntity<ApiMessageResponse> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication) {

        passwordService.changePassword(
                authentication.getName(),
                request.getCurrentPassword(),
                request.getNewPassword()
        );

        return ResponseEntity.ok(
                new ApiMessageResponse("Password changed successfully")
        );
    }


}
