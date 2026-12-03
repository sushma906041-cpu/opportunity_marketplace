package main.java.com.platform.ecom.user.dto;

public record UserProfileResponseDto (
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String role,
        Long storeId,
        boolean enabled,
        boolean emailVerified
) {}
