package main.java.com.platform.ecom.payment.service;


import lombok.RequiredArgsConstructor;
import main.java.com.platform.ecom.order.entity.Order;
import main.java.com.platform.ecom.order.entity.PaymentMethod;
import main.java.com.platform.ecom.order.repository.OrderRepository;
import main.java.com.platform.ecom.payment.dto.CreatePaymentRequest;
import main.java.com.platform.ecom.payment.dto.PaymentResponseDto;
import main.java.com.platform.ecom.payment.entity.Payment;
import main.java.com.platform.ecom.payment.entity.PaymentStatus;
import main.java.com.platform.ecom.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SimplePaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public PaymentResponseDto createPayment(
            String storeKey,
            Long orderId,
            CreatePaymentRequest request) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        // Ensure order belongs to requested store
        if (!order.getStore().getStoreKey().equals(storeKey)) {
            throw new RuntimeException(
                    "Order does not belong to this store");
        }

        if (paymentRepository.findByOrderId(orderId).isPresent()) {
            throw new RuntimeException(
                    "Payment already exists for this order");
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentMethod(request.paymentMethod());
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setAmount(order.getTotalAmount());

        Payment saved = paymentRepository.save(payment);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PaymentResponseDto getOrderPayment(
            String storeKey,
            Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        if (!order.getStore().getStoreKey().equals(storeKey)) {
            throw new RuntimeException("Store mismatch");
        }

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));

        return toResponse(payment);
    }

    private PaymentResponseDto toResponse(Payment payment) {
        return new PaymentResponseDto(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus(),
                payment.getAmount()
        );
    }


    @Transactional(readOnly = true)
    public PaymentResponseDto getAdminOrderPayment(Long orderId) {

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));

        // TODO: Verify that payment.order belongs to
        // the authenticated store admin's store.

        return toResponse(payment);
    }

    @Transactional
    public PaymentResponseDto updatePaymentStatus(
            Long orderId,
            PaymentStatus status) {

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));

        // TODO: Verify store ownership before updating.

        if (payment.getPaymentMethod() == PaymentMethod.COD
                && status == PaymentStatus.PAID) {
            // Allowed when cash has actually been collected.
        }

        payment.setPaymentStatus(status);

        return toResponse(paymentRepository.save(payment));
    }

}