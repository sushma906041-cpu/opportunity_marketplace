package main.java.com.platform.ecom.order.service;


import main.java.com.platform.ecom.auth.entity.User;
import main.java.com.platform.ecom.auth.repository.UserRepository;
import main.java.com.platform.ecom.order.dto.*;
import main.java.com.platform.ecom.order.entity.Order;
import main.java.com.platform.ecom.order.entity.OrderStatus;
import main.java.com.platform.ecom.order.entity.PaymentMethod;
import main.java.com.platform.ecom.order.entity.PaymentStatus;
import main.java.com.platform.ecom.order.mapper.OrderMapper;
import main.java.com.platform.ecom.order.repository.OrderRepository;
import main.java.com.platform.ecom.store.entity.Store;
import main.java.com.platform.ecom.store.repository.StoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final OrderCheckoutService orderCheckoutService;
    private final OrderMapper orderMapper;

    public OrderService(
            OrderRepository orderRepository,
            UserRepository userRepository,
            StoreRepository storeRepository,
            OrderCheckoutService orderCheckoutService,
            OrderMapper orderMapper
    ) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.storeRepository = storeRepository;
        this.orderCheckoutService = orderCheckoutService;
        this.orderMapper = orderMapper;
    }

    // -----------------------------------------
    // AUTHENTICATED USER
    // -----------------------------------------

    private User getAuthenticatedUser() {

        Object principal = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        String email;

        if (principal instanceof UserDetails userDetails) {
            email = userDetails.getUsername();
        } else {
            throw new RuntimeException(
                    "Authenticated user not found"
            );
        }

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found"
                        )
                );
    }

    // -----------------------------------------
    // STORE VALIDATION
    // -----------------------------------------

    private Store getActiveStore(String storeSlug) {

        Store store = storeRepository.findBySlug(storeSlug)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Store not found"
                        )
                );

        if (store.getStatus() !=
                main.java.com.platform.ecom.store.entity.StoreStatus.ACTIVE) {

            throw new RuntimeException(
                    "Store is inactive"
            );
        }

        return store;
    }

    // -----------------------------------------
    // CUSTOMER ORDER CREATION
    // -----------------------------------------

    @Transactional
    public OrderResponseDto createOrder(
            String storeSlug,
            OrderCreateRequestDto request
    ) {

        User customer = getAuthenticatedUser();
        Store store = getActiveStore(storeSlug);

        return orderCheckoutService.createOrder(
                store,
                customer,
                request
        );
    }

    // -----------------------------------------
    // CUSTOMER ORDER HISTORY
    // -----------------------------------------

    public java.util.List<OrderListResponseDto> getMyOrders(
            String storeSlug
    ) {

        User customer = getAuthenticatedUser();
        Store store = getActiveStore(storeSlug);

        return orderRepository
                .findByCustomerAndStoreOrderByCreatedAtDesc(
                        customer,
                        store
                )
                .stream()
                .map(orderMapper::toListDto)
                .toList();
    }

    // -----------------------------------------
    // CUSTOMER ORDER DETAILS
    // -----------------------------------------

    public OrderResponseDto getMyOrder(
            String storeSlug,
            Long orderId
    ) {

        User customer = getAuthenticatedUser();
        Store store = getActiveStore(storeSlug);

        Order order = orderRepository
                .findByIdAndCustomerAndStore(
                        orderId,
                        customer,
                        store
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Order not found"
                        )
                );

        return orderMapper.toResponseDto(order);
    }

    // -----------------------------------------
    // CUSTOMER CANCEL
    // -----------------------------------------

    @Transactional
    public OrderResponseDto cancelCustomerOrder(
            String storeSlug,
            Long orderId
    ) {

        User customer = getAuthenticatedUser();
        Store store = getActiveStore(storeSlug);

        Order order = orderRepository
                .findByIdAndCustomerAndStore(
                        orderId,
                        customer,
                        store
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Order not found"
                        )
                );

        return orderCheckoutService.cancelCustomerOrder(
                order,
                customer
        );
    }

    // -----------------------------------------
    // STORE ADMIN AUTHORIZATION
    // -----------------------------------------

    private Store getAdminStore() {

        User admin = getAuthenticatedUser();

        if (admin.getStore() == null) {
            throw new RuntimeException(
                    "Store admin is not assigned to a store"
            );
        }

        Store store = admin.getStore();

        if (store.getStatus() !=
                main.java.com.platform.ecom.store.entity.StoreStatus.ACTIVE) {

            throw new RuntimeException(
                    "Store is inactive"
            );
        }

        return store;
    }

    // -----------------------------------------
    // ADMIN ORDER LIST
    // -----------------------------------------

    public Page<OrderListResponseDto> getStoreOrders(
            String search,
            OrderStatus status,
            PaymentMethod paymentMethod,
            PaymentStatus paymentStatus,
            LocalDate fromDate,
            LocalDate toDate,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            Pageable pageable
    ) {

        Store store = getAdminStore();

        LocalDateTime from = fromDate != null
                ? fromDate.atStartOfDay()
                : null;

        LocalDateTime to = toDate != null
                ? toDate.atTime(23, 59, 59, 999_999_999)
                : null;

        Page<Order> orders = orderRepository.searchStoreOrders(
                store,
                search,
                status,
                paymentMethod,
                paymentStatus,
                from,
                to,
                minAmount,
                maxAmount,
                pageable
        );

        return orders.map(orderMapper::toListDto);
    }

    // -----------------------------------------
    // ADMIN ORDER DETAILS
    // -----------------------------------------

    public OrderResponseDto getStoreOrder(Long orderId) {

        Store store = getAdminStore();

        Order order = orderRepository
                .findByIdAndStore(orderId, store)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Order not found"
                        )
                );

        return orderMapper.toResponseDto(order);
    }

    // -----------------------------------------
    // ADMIN UPDATE STATUS
    // -----------------------------------------

    @Transactional
    public OrderStatusResponseDto updateOrderStatus(
            Long orderId,
            OrderStatusUpdateDto request
    ) {

        Store store = getAdminStore();

        Order order = orderRepository
                .findByIdAndStore(orderId, store)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Order not found"
                        )
                );

        return orderCheckoutService.updateOrderStatus(
                order,
                request,
                getAuthenticatedUser()
        );
    }

    // -----------------------------------------
    // ADMIN COD COLLECTION
    // -----------------------------------------

    @Transactional
    public CODCollectionResponseDto collectCOD(
            Long orderId,
            CODCollectionRequestDto request
    ) {

        Store store = getAdminStore();

        Order order = orderRepository
                .findByIdAndStore(orderId, store)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Order not found"
                        )
                );

        return orderCheckoutService.collectCOD(
                order,
                request,
                getAuthenticatedUser()
        );
    }

    // -----------------------------------------
    // ADMIN ORDER SUMMARY
    // -----------------------------------------

    public OrderSummaryResponseDto getStoreOrderSummary() {

        Store store = getAdminStore();

        return orderCheckoutService.getStoreOrderSummary(store);
    }
}
