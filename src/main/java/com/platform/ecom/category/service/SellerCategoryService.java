package com.platform.ecom.category.service;



import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import com.platform.ecom.auth.entity.Role;
import com.platform.ecom.auth.entity.User;
import com.platform.ecom.auth.repository.UserRepository;
import com.platform.ecom.category.dto.CategoryRequestDto;
import com.platform.ecom.category.dto.CategoryResponseDto;
import com.platform.ecom.category.entity.Category;
import com.platform.ecom.category.entity.CategoryStatus;
import com.platform.ecom.category.repository.CategoryRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/seller/categories")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_SELLER')")
public class SellerCategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    /**
     * Seller submits a new category.
     * New categories always require admin approval.
     */
    public CategoryResponseDto createCategory(
            CategoryRequestDto request,
            UserDetails userDetails
    ) {

        User seller = getAuthenticatedSeller(userDetails);

        String categoryName = request.name().trim();

        Category category = new Category();

        category.setName(categoryName);
        category.setSlug(generateUniqueSlug(categoryName));
        category.setDescription(request.description());
        category.setCreatedBy(seller);
        category.setStatus(CategoryStatus.PENDING);

        Category savedCategory = categoryRepository.save(category);

        System.out.println(
                "Category submitted for approval: " + savedCategory.getName()
        );

        return mapToResponse(savedCategory);
    }

    /**
     * Returns only categories submitted by the logged-in seller.
     */
    @Transactional(readOnly = true)
    public List<CategoryResponseDto> getMyCategories(
            UserDetails userDetails
    ) {

        User seller = getAuthenticatedSeller(userDetails);

        return categoryRepository
                .findAllByCreatedBy_IdOrderByCreatedAtDesc(seller.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Returns one category only if it belongs to the logged-in seller.
     */
    @Transactional(readOnly = true)
    public CategoryResponseDto getMyCategory(
            Long categoryId,
            UserDetails userDetails
    ) {

        User seller = getAuthenticatedSeller(userDetails);

        Category category = categoryRepository
                .findByIdAndCreatedBy_Id(categoryId, seller.getId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Category not found or you do not have access to it."
                        )
                );

        return mapToResponse(category);
    }

    /**
     * Verifies that the authenticated user is an enabled seller.
     */
    private User getAuthenticatedSeller(UserDetails userDetails) {

        User seller = userRepository
                .findByEmail(userDetails.getUsername())
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found.")
                );

        if (!seller.isEnabled()) {
            throw new AccessDeniedException("Your account is disabled.");
        }

        if (seller.getRole() != Role.SELLER) {
            throw new AccessDeniedException(
                    "Only sellers can manage category submissions."
            );
        }

        return seller;
    }

    /**
     * Generates a unique URL-friendly category slug.
     */
    private String generateUniqueSlug(String name) {

        String baseSlug = name
                .toLowerCase()
                .trim()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");

        if (baseSlug.isBlank()) {
            baseSlug = "category";
        }

        String slug = baseSlug;
        int counter = 1;

        while (categoryRepository.existsBySlug(slug)) {
            slug = baseSlug + "-" + counter;
            counter++;
        }

        return slug;
    }

    /**
     * Converts Category entity into CategoryResponseDto record.
     */
    private CategoryResponseDto mapToResponse(Category category) {

        return new CategoryResponseDto(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getStatus(),
                category.getRejectionReason(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}
