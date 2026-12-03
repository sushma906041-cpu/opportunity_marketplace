package main.java.com.platform.ecom.user.dto;

import jakarta.validation.constraints.Size;

public record CustomerProfileUpdateDto (

        @Size(max = 100)
        String displayName,

        @Size(max = 20)
        String phone
) {}
