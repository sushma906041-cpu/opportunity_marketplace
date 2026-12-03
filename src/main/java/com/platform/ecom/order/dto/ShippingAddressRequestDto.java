package main.java.com.platform.ecom.order.dto;

import jakarta.validation.constraints.NotBlank;

public record ShippingAddressRequestDto(
        @NotBlank String fullName,
        @NotBlank String phone,
        @NotBlank String addressLine1,
        String addressLine2,
        String locality,
        @NotBlank String city,
        @NotBlank String state,
        @NotBlank String postalCode,
        @NotBlank String country,
        String deliveryInstructions
) {}
