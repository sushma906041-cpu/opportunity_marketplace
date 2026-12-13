package com.platform.ecom.platform.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PlatformResendOtpRequest(


        @NotBlank
        @Email
        String email

)
 {
}
