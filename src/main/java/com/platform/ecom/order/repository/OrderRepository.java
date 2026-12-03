package main.java.com.platform.ecom.order.repository;

import main.java.com.platform.ecom.auth.entity.User;
import main.java.com.platform.ecom.order.entity.Order;
import main.java.com.platform.ecom.order.entity.OrderStatus;
import main.java.com.platform.ecom.order.entity.PaymentMethod;
import main.java.com.platform.ecom.order.entity.PaymentStatus;
import main.java.com.platform.ecom.store.entity.Store;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order , Long> {

    Optional<Order> findByIdAndStore(Long id, Store store);

    Optional<Order> findByIdAndCustomerAndStore(
            Long id,
            User customer,
            Store store
    );

    Optional<Order> findByOrderNumberAndStore(
            String orderNumber,
            Store store
    );

    List<Order> findByCustomerAndStoreOrderByCreatedAtDesc(
            User customer,
            Store store
    );

    List<Order> findByStoreOrderByCreatedAtDesc(Store store);

    boolean existsByOrderNumberAndStore(
            String orderNumber,
            Store store
    );

    long countByStoreAndOrderStatus(
            Store store,
            OrderStatus orderStatus
    );

    long countByStoreAndPaymentStatus(
            Store store,
            PaymentStatus paymentStatus
    );

    long countByStoreAndPaymentMethod(
            Store store,
            PaymentMethod paymentMethod
    );

    @Query("""
    SELECT o FROM Order o
    WHERE o.store = :store
    AND (
        :search IS NULL
        OR LOWER(o.orderNumber) LIKE LOWER(CONCAT('%', :search, '%'))
        OR LOWER(o.customer.name) LIKE LOWER(CONCAT('%', :search, '%'))
        OR LOWER(o.customer.email) LIKE LOWER(CONCAT('%', :search, '%'))
    )
    AND (:status IS NULL OR o.orderStatus = :status)
    AND (:paymentMethod IS NULL OR o.paymentMethod = :paymentMethod)
    AND (:paymentStatus IS NULL OR o.paymentStatus = :paymentStatus)
    AND (:fromDate IS NULL OR o.createdAt >= :fromDate)
    AND (:toDate IS NULL OR o.createdAt <= :toDate)
    AND (:minAmount IS NULL OR o.totalAmount >= :minAmount)
    AND (:maxAmount IS NULL OR o.totalAmount <= :maxAmount)
""")
    Page<Order> searchStoreOrders(
            @Param("store") Store store,
            @Param("search") String search,
            @Param("status") OrderStatus status,
            @Param("paymentMethod") PaymentMethod paymentMethod,
            @Param("paymentStatus") PaymentStatus paymentStatus,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            @Param("minAmount") BigDecimal minAmount,
            @Param("maxAmount") BigDecimal maxAmount,
            Pageable pageable
    );
}
