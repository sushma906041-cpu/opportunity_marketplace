package main.java.com.platform.ecom.payment.dto;

import jakarta.validation.constraints.NotNull;

public record PaymentInitiateRequestDto(

        @NotNull
        Long orderId
) {
}
