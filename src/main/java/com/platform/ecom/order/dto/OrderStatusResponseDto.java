package com.platform.ecom.order.dto;

import com.platform.ecom.order.entity.OrderStatus;

import java.time.LocalDateTime;

public record OrderStatusResponseDto(

        Long orderId,
        String orderNumber,
        OrderStatus status,
        LocalDateTime updatedAt
) {
}
