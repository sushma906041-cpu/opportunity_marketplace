package main.java.com.platform.ecom.order.mapper;


import main.java.com.platform.ecom.order.dto.OrderItemResponseDto;
import main.java.com.platform.ecom.order.dto.OrderListResponseDto;
import main.java.com.platform.ecom.order.dto.OrderResponseDto;
import main.java.com.platform.ecom.order.entity.Order;
import main.java.com.platform.ecom.order.entity.OrderItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderMapper {
    public OrderListResponseDto toListDto(Order order) {

        return new OrderListResponseDto(
                order.getId(),
                order.getOrderNumber(),
                order.getOrderStatus(),
                order.getPaymentMethod(),
                order.getPaymentStatus(),
                order.getTotalAmount(),
                order.getItems().size(),
                order.getCreatedAt()
        );
    }

    public OrderResponseDto toResponseDto(Order order) {

        List<OrderItemResponseDto> items = order.getItems()
                .stream()
                .map(this::toItemDto)
                .toList();

        return new OrderResponseDto(
                order.getId(),
                order.getOrderNumber(),
                order.getOrderStatus(),
                order.getPaymentMethod(),
                order.getPaymentStatus(),
                order.getSubtotal(),
                order.getDiscount(),
                order.getShippingCharge(),
                order.getTax(),
                order.getTotalAmount(),
                items,
                order.getShippingAddress(),
                order.getNotes(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

    private OrderItemResponseDto toItemDto(OrderItem item) {

        return new OrderItemResponseDto(
                item.getId(),
                item.getProductName(),
                item.getProductSku(),
                item.getProductImage(),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getSubtotal()
        );
    }
}
