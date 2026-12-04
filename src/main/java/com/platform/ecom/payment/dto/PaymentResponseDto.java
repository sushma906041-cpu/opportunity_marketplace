package com.platform.ecom.payment.dto;

import com.platform.ecom.order.entity.PaymentMethod;
import com.platform.ecom.payment.entity.PaymentMethodType;
import com.platform.ecom.payment.entity.PaymentProviderType;
import com.platform.ecom.payment.entity.PaymentPurpose;
import com.platform.ecom.payment.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponseDto(
        Long paymentId,
        Long orderId,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        BigDecimal amount
) {
}
