package main.java.com.platform.ecom.cart.dto;

import java.math.BigDecimal;

public record CartItemResponseDto(

        Long itemId,
        Long productId,
        String productName,
        String imageUrl,
        BigDecimal price,
        Integer quantity,
        Integer availableQuantity,
        BigDecimal subtotal

) {}