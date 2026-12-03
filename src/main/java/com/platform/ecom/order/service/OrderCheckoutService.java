package main.java.com.platform.ecom.order.service;

import main.java.com.platform.ecom.auth.entity.User;
import main.java.com.platform.ecom.cart.entity.Cart;
import main.java.com.platform.ecom.cart.entity.CartItem;
import main.java.com.platform.ecom.cart.repository.CartRepository;
import main.java.com.platform.ecom.inventory.entity.Inventory;
import main.java.com.platform.ecom.inventory.repository.InventoryRepository;
import main.java.com.platform.ecom.order.dto.*;
import main.java.com.platform.ecom.order.entity.*;
import main.java.com.platform.ecom.order.mapper.OrderMapper;
import main.java.com.platform.ecom.order.repository.OrderRepository;
import main.java.com.platform.ecom.store.entity.Store;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@Transactional
public class OrderCheckoutService {

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;
    private final OrderMapper orderMapper;

    public OrderCheckoutService(
            CartRepository cartRepository,
            OrderRepository orderRepository,
            InventoryRepository inventoryRepository,
            OrderMapper orderMapper
    ) {
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.inventoryRepository = inventoryRepository;
        this.orderMapper = orderMapper;
    }

    // =================================================
    // CREATE ORDER
    // =================================================

    @Transactional
    public OrderResponseDto createOrder(
            Store store,
            User customer,
            OrderCreateRequestDto request
    ) {

        Cart cart = cartRepository
                .findByUserAndStore(customer, store)
                .orElseThrow(() ->
                        new RuntimeException("Cart not found")
                );

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        // Validate inventory and products
        for (CartItem cartItem : cart.getItems()) {

            Inventory inventory = inventoryRepository
                    .findByProductId(
                            cartItem.getProduct().getId()
                    )
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Inventory not found"
                            )
                    );

            if (cartItem.getQuantity() >
                    inventory.getAvailableQuantity()) {

                throw new RuntimeException(
                        "Insufficient stock for "
                                + cartItem.getProduct().getName()
                );
            }

            if (!cartItem.getProduct().isActive()) {
                throw new RuntimeException(
                        "Product is inactive"
                );
            }
        }

        // Create order
        Order order = new Order();

        order.setStore(store);
        order.setCustomer(customer);
        order.setOrderNumber(generateOrderNumber());

        order.setOrderStatus(OrderStatus.PENDING);
        order.setPaymentMethod(request.paymentMethod());
        order.setPaymentStatus(PaymentStatus.PENDING);

        BigDecimal subtotal = BigDecimal.ZERO;

        // Create order items
        for (CartItem cartItem : cart.getItems()) {

            var product = cartItem.getProduct();

            BigDecimal unitPrice = product.getPrice();

            BigDecimal itemSubtotal = unitPrice.multiply(
                    BigDecimal.valueOf(cartItem.getQuantity())
            );

            subtotal = subtotal.add(itemSubtotal);

            OrderItem orderItem = new OrderItem();

            orderItem.setProduct(product);
            orderItem.setProductName(product.getName());
            orderItem.setProductSku(product.getSku());
            orderItem.setProductImage(null);
            orderItem.setUnitPrice(unitPrice);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setSubtotal(itemSubtotal);

            order.addItem(orderItem);
        }

        // V1 pricing
        BigDecimal discount = BigDecimal.ZERO;
        BigDecimal shippingCharge = BigDecimal.ZERO;
        BigDecimal tax = BigDecimal.ZERO;

        BigDecimal totalAmount = subtotal
                .subtract(discount)
                .add(shippingCharge)
                .add(tax);

        order.setSubtotal(subtotal);
        order.setDiscount(discount);
        order.setShippingCharge(shippingCharge);
        order.setTax(tax);
        order.setTotalAmount(totalAmount);

        // Address snapshot
        OrderAddress address = createAddressSnapshot(request);

        order.setShippingAddress(address);

        order.setNotes(request.notes());

        // Save order
        Order savedOrder = orderRepository.save(order);

        // Initial status history
        OrderStatusHistory history = new OrderStatusHistory();

        history.setOrderStatus(OrderStatus.PENDING);
        history.setNote("Order created");
        history.setChangedBy(customer);

        savedOrder.addStatusHistory(history);

        orderRepository.save(savedOrder);

        // Empty cart after order creation
        cart.getItems().clear();
        cartRepository.save(cart);

        return orderMapper.toResponseDto(savedOrder);
    }

    // =================================================
    // ADDRESS SNAPSHOT
    // =================================================

    private OrderAddress createAddressSnapshot(
            OrderCreateRequestDto request
    ) {

        OrderAddress address = new OrderAddress();

        address.setFullName(request.fullName());
        address.setPhone(request.phone());
        address.setAddressLine1(request.addressLine1());
        address.setAddressLine2(request.addressLine2());
        address.setCity(request.city());
        address.setState(request.state());
        address.setPostalCode(request.postalCode());
        address.setCountry(request.country());

        return address;
    }

    // =================================================
    // CANCEL CUSTOMER ORDER
    // =================================================

    @Transactional
    public OrderResponseDto cancelCustomerOrder(
            Order order,
            User customer
    ) {

        if (order.getOrderStatus() != OrderStatus.PENDING
                && order.getOrderStatus() != OrderStatus.CONFIRMED) {

            throw new RuntimeException(
                    "Order cannot be cancelled at this stage"
            );
        }

        restoreStock(order);

        order.setOrderStatus(OrderStatus.CANCELLED);

        OrderStatusHistory history = new OrderStatusHistory();

        history.setOrderStatus(OrderStatus.CANCELLED);
        history.setNote("Cancelled by customer");
        history.setChangedBy(customer);

        order.addStatusHistory(history);

        return orderMapper.toResponseDto(
                orderRepository.save(order)
        );
    }

    // =================================================
    // UPDATE ORDER STATUS
    // =================================================

    @Transactional
    public OrderStatusResponseDto updateOrderStatus(
            Order order,
            OrderStatusUpdateDto request,
            User admin
    ) {

        OrderStatus newStatus = request.status();

        validateStatusTransition(
                order.getOrderStatus(),
                newStatus
        );

        // Restore inventory when an admin cancels
        if (newStatus == OrderStatus.CANCELLED) {
            restoreStock(order);
        }

        order.setOrderStatus(newStatus);

        OrderStatusHistory history =
                new OrderStatusHistory();

        history.setOrderStatus(newStatus);
        history.setNote(request.note());
        history.setChangedBy(admin);

        order.addStatusHistory(history);

        Order savedOrder = orderRepository.save(order);

        return new OrderStatusResponseDto(
                savedOrder.getId(),
                savedOrder.getOrderNumber(),
                savedOrder.getOrderStatus(),
                savedOrder.getUpdatedAt()
        );
    }

    // =================================================
    // STATUS TRANSITION VALIDATION
    // =================================================

    private void validateStatusTransition(
            OrderStatus current,
            OrderStatus next
    ) {

        if (current == next) {
            throw new RuntimeException(
                    "Order is already in this status"
            );
        }

        if (current == OrderStatus.CANCELLED
                || current == OrderStatus.RETURNED
                || current == OrderStatus.DELIVERED) {

            throw new RuntimeException(
                    "This order status cannot be changed"
            );
        }

        if (next == OrderStatus.PENDING) {
            throw new RuntimeException(
                    "Cannot move an order back to pending"
            );
        }
    }

    // =================================================
    // RESTORE INVENTORY
    // =================================================

    private void restoreStock(Order order) {

        for (OrderItem item : order.getItems()) {

            Inventory inventory = inventoryRepository
                    .findByProductId(
                            item.getProduct().getId()
                    )
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Inventory not found"
                            )
                    );

            inventory.setQuantity(
                    inventory.getQuantity()
                            + item.getQuantity()
            );

            inventoryRepository.save(inventory);
        }
    }

    // =================================================
    // COD COLLECTION
    // =================================================

    @Transactional
    public CODCollectionResponseDto collectCOD(
            Order order,
            CODCollectionRequestDto request,
            User admin
    ) {

        if (order.getPaymentMethod() != PaymentMethod.COD) {
            throw new RuntimeException(
                    "This order is not a COD order"
            );
        }

        if (order.getOrderStatus() != OrderStatus.DELIVERED) {
            throw new RuntimeException(
                    "COD can only be collected for delivered orders"
            );
        }

        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new RuntimeException(
                    "Order is already fully paid"
            );
        }

        BigDecimal amount = request.amountCollected();

        if (amount.compareTo(order.getTotalAmount()) > 0) {
            throw new RuntimeException(
                    "Collected amount exceeds order total"
            );
        }

        // V1 assumption: a single collection only.
        // Partial collection will require a Payment entity.
        if (amount.compareTo(order.getTotalAmount()) != 0) {
            throw new RuntimeException(
                    "Partial COD collection is not supported in V1"
            );
        }

        order.setPaymentStatus(PaymentStatus.PAID);

        OrderStatusHistory history =
                new OrderStatusHistory();

        history.setOrderStatus(order.getOrderStatus());
        history.setNote(
                "COD collected: " + amount
                        + ". " + request.note()
        );
        history.setChangedBy(admin);

        order.addStatusHistory(history);

        Order savedOrder = orderRepository.save(order);

        return new CODCollectionResponseDto(
                savedOrder.getId(),
                savedOrder.getOrderNumber(),
                amount,
                savedOrder.getPaymentStatus(),
                savedOrder.getUpdatedAt()
        );
    }

    // =================================================
    // ORDER SUMMARY
    // =================================================

    public OrderSummaryResponseDto getStoreOrderSummary(
            Store store
    ) {

        long totalOrders =
                orderRepository.countByStoreAndOrderStatus(
                        store,
                        OrderStatus.PENDING
                )
                        + orderRepository.countByStoreAndOrderStatus(
                        store,
                        OrderStatus.CONFIRMED
                )
                        + orderRepository.countByStoreAndOrderStatus(
                        store,
                        OrderStatus.PROCESSING
                )
                        + orderRepository.countByStoreAndOrderStatus(
                        store,
                        OrderStatus.SHIPPED
                )
                        + orderRepository.countByStoreAndOrderStatus(
                        store,
                        OrderStatus.OUT_FOR_DELIVERY
                )
                        + orderRepository.countByStoreAndOrderStatus(
                        store,
                        OrderStatus.DELIVERED
                )
                        + orderRepository.countByStoreAndOrderStatus(
                        store,
                        OrderStatus.CANCELLED
                )
                        + orderRepository.countByStoreAndOrderStatus(
                        store,
                        OrderStatus.RETURNED
                );

        long pending = orderRepository
                .countByStoreAndOrderStatus(
                        store,
                        OrderStatus.PENDING
                );

        long confirmed = orderRepository
                .countByStoreAndOrderStatus(
                        store,
                        OrderStatus.CONFIRMED
                );

        long processing = orderRepository
                .countByStoreAndOrderStatus(
                        store,
                        OrderStatus.PROCESSING
                );

        long shipped = orderRepository
                .countByStoreAndOrderStatus(
                        store,
                        OrderStatus.SHIPPED
                );

        long delivered = orderRepository
                .countByStoreAndOrderStatus(
                        store,
                        OrderStatus.DELIVERED
                );

        long cancelled = orderRepository
                .countByStoreAndOrderStatus(
                        store,
                        OrderStatus.CANCELLED
                );

        long unpaid = orderRepository
                .countByStoreAndPaymentStatus(
                        store,
                        PaymentStatus.PENDING
                );

        return new OrderSummaryResponseDto(
                totalOrders,
                pending,
                confirmed,
                processing,
                shipped,
                delivered,
                cancelled,
                unpaid
        );
    }

    // =================================================
    // ORDER NUMBER
    // =================================================

    private String generateOrderNumber() {

        return "ORD-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12)
                .toUpperCase();
    }
}
