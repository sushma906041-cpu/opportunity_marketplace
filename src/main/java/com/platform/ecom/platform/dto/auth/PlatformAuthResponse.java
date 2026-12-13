package com.platform.ecom.platform.dto.auth;

import java.util.List;

public record PlatformAuthResponse(

        String accessToken,

        String tokenType,

long expiresIn,

PlatformAccountResponse user

) {

public record PlatformAccountResponse(
        Long id,
        String name,
        String email,
        List<String> authorities
) {}
}
