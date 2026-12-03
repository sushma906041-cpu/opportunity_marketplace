package main.java.com.platform.ecom.payment.dto;

import main.java.com.platform.ecom.order.entity.PaymentMethod;
import main.java.com.platform.ecom.payment.entity.PaymentMethodType;
import main.java.com.platform.ecom.payment.entity.PaymentProviderType;
import main.java.com.platform.ecom.payment.entity.PaymentPurpose;
import main.java.com.platform.ecom.payment.entity.PaymentStatus;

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
