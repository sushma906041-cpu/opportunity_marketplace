package com.platform.ecom.payment.dto;

import jakarta.validation.constraints.NotNull;
import com.platform.ecom.order.entity.PaymentStatus;

public class UpdatePaymentRequest {
    @NotNull
    PaymentStatus paymentStatus;
}
