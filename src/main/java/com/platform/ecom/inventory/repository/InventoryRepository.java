package main.java.com.platform.ecom.inventory.repository;

import jakarta.persistence.LockModeType;
import main.java.com.platform.ecom.inventory.entity.Inventory;
import main.java.com.platform.ecom.store.entity.StoreStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<
        Inventory , Long> {

    // Find inventory for a product belonging to a specific store
    Optional<Inventory> findByProduct_IdAndProduct_Store_Id(
            Long productId,
            Long storeId
    );

    Optional<Inventory> findByProductId(Long productId);

    Optional<Inventory> findByProduct_Id(Long productId);

    // Check whether inventory already exists for a product
    boolean existsByProduct_Id(Long productId);

    // Lock inventory row while adjusting stock
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT i
        FROM Inventory i
        WHERE i.product.id = :productId
          AND i.product.store.id = :storeId
        """)
    Optional<Inventory> findByProductAndStoreForUpdate(
            @Param("productId") Long productId,
            @Param("storeId") Long storeId
    );

    // Public: find inventory for an active product in an active category
    @Query("""
        SELECT i
        FROM Inventory i
        JOIN i.product p
        JOIN p.store s
        JOIN p.category c
        WHERE p.slug = :slug
          AND s.storeKey = :storeKey
          AND p.active = true
          AND c.active = true
          AND s.status = :status
        """)
    Optional<Inventory> findPublicInventory(
            @Param("storeKey") String storeKey,
            @Param("slug") String slug,
            @Param("status") StoreStatus status
    );
}
