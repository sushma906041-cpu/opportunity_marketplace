package main.java.com.platform.ecom.product.repository;

import main.java.com.platform.ecom.product.entity.Product;
import main.java.com.platform.ecom.store.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Admin: all products belonging to a store
    List<Product> findAllByStore_IdOrderByCreatedAtDesc(Long storeId);

    // Admin: find product only inside current store
    Optional<Product> findByIdAndStore_Id(Long id, Long storeId);

    // Check SKU uniqueness inside a store
    boolean existsByStore_IdAndSku(Long storeId, String sku);

    boolean existsByStore_IdAndSkuAndIdNot(
            Long storeId,
            String sku,
            Long productId
    );

    Optional<Product> findByIdAndStoreAndActiveTrue(
            Long id,
            Store store
    );

    // Check slug uniqueness inside a store
    boolean existsByStore_IdAndSlug(Long storeId, String slug);

    boolean existsByStore_IdAndSlugAndIdNot(
            Long storeId,
            String slug,
            Long productId
    );

    // Public: all active products belonging to a store
    List<Product> findAllByStore_IdAndActiveTrueOrderByCreatedAtDesc(
            Long storeId
    );

    // Public: one active product by slug and store
    Optional<Product> findByStore_IdAndSlugAndActiveTrue(
            Long storeId,
            String slug
    );

    // Public: active products in a specific category and store
    List<Product> findAllByStore_IdAndCategory_IdAndActiveTrueOrderByCreatedAtDesc(
            Long storeId,
            Long categoryId
    );

    // Public: search products by name or description within a store

    @Query("""
    SELECT p
    FROM Product p
    WHERE p.store.id = :storeId
      AND p.active = true
      AND p.category.active = true
    ORDER BY p.createdAt DESC
    """)
    List<Product> findPublicProducts(
            @Param("storeId") Long storeId
    );

    @Query("""
    SELECT p
    FROM Product p
    WHERE p.store.id = :storeId
      AND p.active = true
      AND p.category.active = true
      AND p.category.id = :categoryId
    ORDER BY p.createdAt DESC
    """)
    List<Product> findPublicProductsByCategory(
            @Param("storeId") Long storeId,
            @Param("categoryId") Long categoryId
    );

    @Query("""
    SELECT p
    FROM Product p
    WHERE p.store.id = :storeId
      AND p.active = true
      AND p.category.active = true
      AND (
          LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
          OR LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%'))
          OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :search, '%'))
      )
    ORDER BY p.createdAt DESC
    """)
    List<Product> searchStoreProducts(
            @Param("storeId") Long storeId,
            @Param("search") String search
    );


    //----------------filter------------------------
    @Query("""
        SELECT DISTINCT p
        FROM Product p
        JOIN p.store s
        JOIN p.category c
        LEFT JOIN FETCH p.images
        WHERE s.id = :storeId
          AND p.active = true
          AND c.active = true
          AND (:categorySlug IS NULL OR c.slug = :categorySlug)
          AND (
                :search IS NULL
                OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%'))
              )
          AND (:minPrice IS NULL OR p.price >= :minPrice)
          AND (:maxPrice IS NULL OR p.price <= :maxPrice)
          AND (:featured IS NULL OR p.featured = :featured)
        ORDER BY p.createdAt DESC
        """)
    List<Product> filterPublicProducts(
            @Param("storeId") Long storeId,
            @Param("categorySlug") String categorySlug,
            @Param("search") String search,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("featured") Boolean featured
    );

}
