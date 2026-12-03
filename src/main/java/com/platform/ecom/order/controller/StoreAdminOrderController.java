package main.java.com.platform.ecom.order.controller;

import main.java.com.platform.ecom.order.dto.*;
import main.java.com.platform.ecom.order.entity.OrderStatus;
import main.java.com.platform.ecom.order.entity.PaymentMethod;
import main.java.com.platform.ecom.order.entity.PaymentStatus;
import main.java.com.platform.ecom.order.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/store-admin/orders")
@PreAuthorize("hasAuthority('ROLE_STORE_ADMIN')")
public class StoreAdminOrderController {

    private final OrderService orderService;

    public StoreAdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<Page<OrderListResponseDto>> getOrders(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) PaymentMethod paymentMethod,
            @RequestParam(required = false) PaymentStatus paymentStatus,
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            Pageable pageable) {

        return ResponseEntity.ok(
                orderService.getStoreOrders(
                        search, status, paymentMethod,
                        paymentStatus, fromDate, toDate,
                        minAmount, maxAmount, pageable
                )
        );
    }

    @GetMapping("/summary")
    public ResponseEntity<OrderSummaryResponseDto> getSummary() {

        return ResponseEntity.ok(
                orderService.getStoreOrderSummary()
        );
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponseDto> getOrder(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                orderService.getStoreOrder(orderId)
        );
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderStatusResponseDto> updateStatus(
            @PathVariable Long orderId,
            @RequestBody OrderStatusUpdateDto request) {

        return ResponseEntity.ok(
                orderService.updateOrderStatus(orderId, request)
        );
    }

    @PatchMapping("/{orderId}/payment/collect-cod")
    public ResponseEntity<CODCollectionResponseDto> collectCOD(
            @PathVariable Long orderId,
            @RequestBody CODCollectionRequestDto request) {

        return ResponseEntity.ok(
                orderService.collectCOD(orderId, request)
        );
    }
}
