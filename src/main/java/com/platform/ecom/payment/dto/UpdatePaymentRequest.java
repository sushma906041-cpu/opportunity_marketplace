package main.java.com.platform.ecom.payment.dto;

import jakarta.validation.constraints.NotNull;
import main.java.com.platform.ecom.order.entity.PaymentStatus;

public class UpdatePaymentRequest {
    @NotNull
    PaymentStatus paymentStatus;
}
