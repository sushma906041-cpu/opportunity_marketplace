package main.java.com.platform.ecom.payment.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import main.java.com.platform.ecom.payment.dto.PaymentResponseDto;
import main.java.com.platform.ecom.payment.dto.UpdatePaymentStatusRequest;
import main.java.com.platform.ecom.payment.service.SimplePaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/store-admin/payments")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_STORE_ADMIN')")
public class StoreAdminPaymentController {

    private final SimplePaymentService paymentService;

    @GetMapping("/{orderId}/payment")
    public ResponseEntity<PaymentResponseDto> getPayment(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                paymentService.getAdminOrderPayment(orderId)
        );
    }

    @PatchMapping("/{orderId}/payment/status")
    public ResponseEntity<PaymentResponseDto> updateStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody UpdatePaymentStatusRequest request) {

        return ResponseEntity.ok(
                paymentService.updatePaymentStatus(
                        orderId, request.paymentStatus()
                )
        );
    }
}
