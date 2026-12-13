package com.platform.ecom.platform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PlatformOtpVerificationRequest (
        @NotBlank
        @Email
        String email,

        @NotBlank
        @Pattern(
                regexp = "^[0-9]{6}$",
                message = "OTP must contain exactly 6 digits"
        )
        String otp
){
}
