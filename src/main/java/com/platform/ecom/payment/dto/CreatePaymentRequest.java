package main.java.com.platform.ecom.payment.dto;

import jakarta.validation.constraints.NotNull;
import main.java.com.platform.ecom.order.entity.PaymentMethod;

public record CreatePaymentRequest(
        @NotNull PaymentMethod paymentMethod
) {
}
