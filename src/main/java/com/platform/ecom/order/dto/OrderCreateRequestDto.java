package main.java.com.platform.ecom.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import main.java.com.platform.ecom.order.entity.PaymentMethod;

public record OrderCreateRequestDto(

        @NotNull
        PaymentMethod paymentMethod,

        @NotBlank
        String fullName,

        @NotBlank
        String phone,

        @NotBlank
        String addressLine1,

        String addressLine2,

        @NotBlank
        String city,

        @NotBlank
        String state,

        @NotBlank
        String postalCode,

        @NotBlank
        String country,

        @Size(max = 1000)
        String notes

) {}