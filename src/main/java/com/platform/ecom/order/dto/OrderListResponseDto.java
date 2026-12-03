package main.java.com.platform.ecom.order.dto;

import main.java.com.platform.ecom.order.entity.OrderStatus;
import main.java.com.platform.ecom.order.entity.PaymentMethod;
import main.java.com.platform.ecom.order.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderListResponseDto(

        Long id,
        String orderNumber,
        OrderStatus orderStatus,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        BigDecimal totalAmount,
        Integer totalItems,
        LocalDateTime createdAt
) {
}
