package main.java.com.platform.ecom.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record PaymentCollectionRequestDto (
        @NotNull
        @DecimalMin("0.01")
        BigDecimal amountCollected,

        @Size(max = 250)
        String note
){
}
