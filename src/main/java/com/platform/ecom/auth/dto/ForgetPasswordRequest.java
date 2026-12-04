
package com.platform.ecom.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ForgetPasswordRequest(

        @NotBlank
        @Email
        String email

) {}
