package main.java.com.platform.ecom.user.dto;

public record CustomerIdentityResponseDto(
        Long membershipId,
        Long userId,
        String name,
        String email,
        String displayName,
        String phone,
        String storeName,
        String role,
        String status
) {
}
