package main.java.com.platform.ecom.order.dto;

import java.math.BigDecimal;

public record OrderItemResponseDto(

        Long id,
        String productName,
        String productSku,
        String productImage,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal subtotal
) {
}
