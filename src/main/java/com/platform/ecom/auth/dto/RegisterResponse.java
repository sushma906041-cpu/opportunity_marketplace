
package com.platform.ecom.auth.dto;

public record RegisterResponse(
        Long id,
        String name,
        String email,
        String message
) {}
