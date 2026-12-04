package com.platform.ecom.payment.dto;

import jakarta.validation.constraints.NotNull;
import com.platform.ecom.payment.entity.PaymentStatus;

public record UpdatePaymentStatusRequest (
        @NotNull PaymentStatus paymentStatus
) {}