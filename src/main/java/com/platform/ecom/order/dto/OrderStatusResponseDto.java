package main.java.com.platform.ecom.order.dto;

import main.java.com.platform.ecom.order.entity.OrderStatus;

import java.time.LocalDateTime;

public record OrderStatusResponseDto(

        Long orderId,
        String orderNumber,
        OrderStatus status,
        LocalDateTime updatedAt
) {
}
