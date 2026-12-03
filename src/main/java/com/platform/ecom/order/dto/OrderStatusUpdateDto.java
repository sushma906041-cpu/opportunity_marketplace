package main.java.com.platform.ecom.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import main.java.com.platform.ecom.order.entity.OrderStatus;

public record OrderStatusUpdateDto(
        @NotNull OrderStatus status,
        @Size(max = 500) String note
) {
}
