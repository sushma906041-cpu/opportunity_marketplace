package com.platform.ecom.payment.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.platform.ecom.payment.dto.CreatePaymentRequest;
import com.platform.ecom.payment.dto.PaymentResponseDto;
import com.platform.ecom.payment.dto.PublicPaymentOptionsDto;
import com.platform.ecom.payment.service.PaymentService;
import com.platform.ecom.payment.service.SimplePaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/stores/{storeKey}")
@RequiredArgsConstructor
public class PublicPaymentController {

    private final SimplePaymentService paymentService;
    private final PaymentService paymentOptionsService;

    @GetMapping("/payments/options")
    public ResponseEntity<PublicPaymentOptionsDto> getOptions(
            @PathVariable String storeKey) {

        return ResponseEntity.ok(
                paymentOptionsService.getPublicPaymentOptions(storeKey)
        );
    }

    @PostMapping("/orders/{orderId}/payment")
    public ResponseEntity<PaymentResponseDto> createPayment(
            @PathVariable String storeKey,
            @PathVariable Long orderId,
            @Valid @RequestBody CreatePaymentRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                paymentService.createPayment(storeKey, orderId, request)
        );
    }

    @GetMapping("/orders/{orderId}/payment")
    public ResponseEntity<PaymentResponseDto> getPayment(
            @PathVariable String storeKey,
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                paymentService.getOrderPayment(storeKey, orderId)
        );
    }
}
