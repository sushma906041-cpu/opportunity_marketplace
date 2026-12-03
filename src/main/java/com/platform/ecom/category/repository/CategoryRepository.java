package main.java.com.platform.ecom.category.repository;

import main.java.com.platform.ecom.category.entity.Category;
import main.java.com.platform.ecom.inventory.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category,Long> {

    // Get all categories belonging to a particular store
    List<Category> findAllByStore_IdOrderByNameAsc(Long storeId);

    // Find a category only if it belongs to the requested store
    Optional<Category> findByIdAndStore_Id(Long id, Long storeId);

    // Check whether a slug already exists in this store
    boolean existsByStore_IdAndSlug(Long storeId, String slug);

    // Check duplicate slug while excluding the category being updated
    boolean existsByStore_IdAndSlugAndIdNot(
            Long storeId,
            String slug,
            Long categoryId
    );

    Optional<Category> findByStore_IdAndSlugAndActiveTrue(
            Long storeId,
            String slug
    );

    // All active categories belonging to one store
    List<Category> findAllByStore_IdAndActiveTrueOrderByNameAsc(Long storeId);
}
