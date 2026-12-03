package main.java.com.platform.ecom.order.controller;

import main.java.com.platform.ecom.order.dto.OrderCreateRequestDto;
import main.java.com.platform.ecom.order.dto.OrderListResponseDto;
import main.java.com.platform.ecom.order.dto.OrderResponseDto;
import main.java.com.platform.ecom.order.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/stores/{storeSlug}/orders")
public class PublicOrderController {

    private final OrderService orderService;

    public PublicOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponseDto> createOrder(
            @PathVariable String storeSlug,
            @RequestBody OrderCreateRequestDto request) {

        return ResponseEntity.ok(
                orderService.createOrder(storeSlug, request)
        );
    }

    @GetMapping("/my")
    public ResponseEntity<List<OrderListResponseDto>> getMyOrders(
            @PathVariable String storeSlug) {

        return ResponseEntity.ok(
                orderService.getMyOrders(storeSlug)
        );
    }

    @GetMapping("/my/{orderId}")
    public ResponseEntity<OrderResponseDto> getMyOrder(
            @PathVariable String storeSlug,
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                orderService.getMyOrder(storeSlug, orderId)
        );
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponseDto> cancelOrder(
            @PathVariable String storeSlug,
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                orderService.cancelCustomerOrder(storeSlug, orderId)
        );
    }
}
