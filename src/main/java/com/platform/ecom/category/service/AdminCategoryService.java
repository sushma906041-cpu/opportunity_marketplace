package com.platform.ecom.category.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import com.platform.ecom.auth.entity.Role;
import com.platform.ecom.auth.entity.User;
import com.platform.ecom.auth.repository.UserRepository;
import com.platform.ecom.category.dto.CategoryResponseDto;
import com.platform.ecom.category.entity.Category;
import com.platform.ecom.category.entity.CategoryStatus;
import com.platform.ecom.category.repository.CategoryRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminCategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    // ADMIN: view pending category submissions
    @Transactional(readOnly = true)
    public List<CategoryResponseDto> getPendingCategories() {

        return categoryRepository
                .findAllByStatusOrderByCreatedAtAsc(CategoryStatus.PENDING)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ADMIN: view a category submission
    @Transactional(readOnly = true)
    public CategoryResponseDto getCategoryById(Long categoryId) {

        return mapToResponse(findCategory(categoryId));
    }

    // ADMIN: approve a pending category
    public CategoryResponseDto approveCategory(
            Long categoryId,
            UserDetails userDetails
    ) {

        User admin = getCurrentAdmin(userDetails);
        Category category = findPendingCategory(categoryId);

        category.setStatus(CategoryStatus.APPROVED);
        category.setReviewedBy(admin);
        category.setReviewedAt(LocalDateTime.now());
        category.setRejectionReason(null);

        return mapToResponse(categoryRepository.save(category));
    }

    // ADMIN: reject a pending category
    public CategoryResponseDto rejectCategory(
            Long categoryId,
            String rejectionReason,
            UserDetails userDetails
    ) {

        if (rejectionReason == null || rejectionReason.isBlank()) {
            throw new IllegalArgumentException(
                    "Rejection reason is required"
            );
        }

        if (rejectionReason.length() > 500) {
            throw new IllegalArgumentException(
                    "Rejection reason cannot exceed 500 characters"
            );
        }

        User admin = getCurrentAdmin(userDetails);
        Category category = findPendingCategory(categoryId);

        category.setStatus(CategoryStatus.REJECTED);
        category.setReviewedBy(admin);
        category.setReviewedAt(LocalDateTime.now());
        category.setRejectionReason(rejectionReason.trim());

        return mapToResponse(categoryRepository.save(category));
    }

    // ADMIN: deactivate an already approved category
    public CategoryResponseDto deactivateCategory(
            Long categoryId,
            UserDetails userDetails
    ) {

        User admin = getCurrentAdmin(userDetails);
        Category category = findCategory(categoryId);

        if (category.getStatus() != CategoryStatus.APPROVED) {
            throw new IllegalStateException(
                    "Only approved categories can be deactivated"
            );
        }

        category.setStatus(CategoryStatus.INACTIVE);
        category.setReviewedBy(admin);
        category.setReviewedAt(LocalDateTime.now());

        return mapToResponse(categoryRepository.save(category));
    }

    private Category findCategory(Long categoryId) {

        return categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Category not found")
                );
    }

    private Category findPendingCategory(Long categoryId) {

        Category category = findCategory(categoryId);

        if (category.getStatus() != CategoryStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending categories can be reviewed"
            );
        }

        return category;
    }

    private User getCurrentAdmin(UserDetails userDetails) {

        User user = userRepository.findByEmail(
                userDetails.getUsername()
        ).orElseThrow(() ->
                new EntityNotFoundException("Admin not found")
        );

        if (!user.isEnabled()) {
            throw new IllegalStateException("Admin account is disabled");
        }

        if (user.getRole() != Role.ADMIN) {
            throw new IllegalStateException(
                    "Only platform admins can review categories"
            );
        }

        return user;
    }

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