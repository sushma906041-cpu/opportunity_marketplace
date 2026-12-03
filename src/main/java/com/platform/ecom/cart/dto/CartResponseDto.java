package main.java.com.platform.ecom.cart.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartResponseDto(

        Long cartId,
        Long storeId,
        String storeName,
        List<CartItemResponseDto> items,
        Integer totalItems,
        BigDecimal subtotal

) {}