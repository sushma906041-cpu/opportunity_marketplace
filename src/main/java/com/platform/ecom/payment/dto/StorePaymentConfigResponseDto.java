package com.platform.ecom.payment.dto;

import com.platform.ecom.payment.entity.PaymentProviderType;

import java.math.BigDecimal;

public record StorePaymentConfigResponseDto(


        Long id,
        boolean codEnabled,
        boolean manualPaymentEnabled,
        String manualPaymentInstructions
) {
}
