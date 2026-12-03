package main.java.com.platform.ecom.order.dto;

import java.math.BigDecimal;

public record OrderSummaryResponseDto(

        long totalOrders,
        long pendingOrders,
        long confirmedOrders,
        long processingOrders,
        long shippedOrders,
        long deliveredOrders,
        long cancelledOrders,
        long unpaidOrders
) {
}
