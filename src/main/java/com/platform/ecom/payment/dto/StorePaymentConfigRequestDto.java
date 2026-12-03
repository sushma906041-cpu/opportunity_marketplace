package main.java.com.platform.ecom.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import main.java.com.platform.ecom.payment.entity.PaymentProviderType;

import java.math.BigDecimal;

public record StorePaymentConfigRequestDto(
        boolean codEnabled,
        boolean manualPaymentEnabled,

        @Size(max = 1000)
        String manualPaymentInstructions

) {
}
