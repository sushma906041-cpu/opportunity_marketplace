package com.platform.ecom.order.dto;

import com.platform.ecom.order.entity.OrderStatus;
import com.platform.ecom.order.entity.PaymentMethod;
import com.platform.ecom.order.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponseDto(
        Long id,
        String orderNumber,
        OrderStatus orderStatus,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        BigDecimal subtotal,
        BigDecimal discount,
        BigDecimal shippingCharge,
        BigDecimal tax,
        BigDecimal totalAmount,
        List<OrderItemResponseDto> items,
        Object shippingAddress,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
