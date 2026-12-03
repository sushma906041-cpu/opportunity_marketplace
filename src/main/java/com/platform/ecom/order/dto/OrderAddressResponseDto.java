package main.java.com.platform.ecom.order.dto;

public record OrderAddressResponseDto(
        String fullName,
        String phone,
        String addressLine1,
        String addressLine2,
        String locality,
        String city,
        String state,
        String postalCode,
        String country,
        String deliveryInstructions
) {}
