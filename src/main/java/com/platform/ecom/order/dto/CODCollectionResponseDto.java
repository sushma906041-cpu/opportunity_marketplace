package main.java.com.platform.ecom.order.dto;

import main.java.com.platform.ecom.order.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CODCollectionResponseDto(

        Long orderId,
        String orderNumber,
        BigDecimal amountCollected,
        PaymentStatus paymentStatus,
        LocalDateTime updatedAt

) {
}
