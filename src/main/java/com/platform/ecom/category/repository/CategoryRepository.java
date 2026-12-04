package com.platform.ecom.category.repository;

import com.platform.ecom.category.entity.Category;
import com.platform.ecom.category.entity.CategoryStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category,Long> {

    List<Category> findAllByStatusOrderByNameAsc(CategoryStatus status);

    Optional<Category> findByIdAndStatus(Long id, CategoryStatus status);

    Optional<Category> findBySlugAndStatus(String slug, CategoryStatus status);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, Long id);

    List<Category> findAllByCreatedBy_IdOrderByCreatedAtDesc(Long sellerId);


    Optional<Category> findByIdAndCreatedBy_Id(Long categoryId, Long sellerId);

    List<Category> findAllByStatusOrderByCreatedAtAsc(CategoryStatus status);


}