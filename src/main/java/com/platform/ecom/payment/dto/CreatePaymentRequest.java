package com.platform.ecom.payment.dto;

import jakarta.validation.constraints.NotNull;
import com.platform.ecom.order.entity.PaymentMethod;

public record CreatePaymentRequest(
        @NotNull PaymentMethod paymentMethod
) {
}
