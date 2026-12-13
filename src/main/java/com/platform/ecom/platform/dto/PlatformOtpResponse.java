package com.platform.ecom.platform.dto;

public record PlatformOtpResponse(
        String message,
        String email,
        long expiresIn ,
        String token

) {}