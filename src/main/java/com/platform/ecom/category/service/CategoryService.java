package com.platform.ecom.category.service;


import com.platform.ecom.auth.entity.User;
import com.platform.ecom.auth.repository.UserRepository;
import com.platform.ecom.auth.service.permission.WebsitePermissionService;
import com.platform.ecom.category.dto.request.CreateCategoryRequest;
import com.platform.ecom.category.dto.request.ReviewCategoryRequest;
import com.platform.ecom.category.dto.request.UpdateCategoryRequest;
import com.platform.ecom.category.dto.response.CategoryPublicResponseDto;
import com.platform.ecom.category.dto.response.CategoryResponseDto;
import com.platform.ecom.category.entity.Category;
import com.platform.ecom.category.entity.CategoryStatus;
import com.platform.ecom.category.repository.CategoryRepository;
import com.platform.ecom.website.website.access.WebsiteUserIdentity;
import com.platform.ecom.website.website.entity.Website;
import com.platform.ecom.website.website.repository.WebsiteRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;


@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final WebsiteRepository websiteRepository;
    private final WebsitePermissionService websitePermissionService;

    // CREATE CATEGORY
    public CategoryResponseDto createCategory(
            Long websiteId,
            CreateCategoryRequest request,
            Authentication authentication
    ) {

        requirePermission(websiteId, authentication, "category.create");

        User user = getCurrentUser(authentication);

        Website website = getWebsite(websiteId);

        String slug = generateSlug(request.name());

        if (categoryRepository.existsByWebsite_IdAndSlug(
                websiteId, slug
        )) {
            throw new IllegalArgumentException(
                    "Category with this name already exists"
            );
        }

        Category category = new Category();

        category.setWebsite(website);
        category.setCreatedBy(user);
        category.setName(request.name().trim());
        category.setSlug(slug);
        category.setDescription(request.description());
        category.setStatus(CategoryStatus.PENDING);

        return mapToResponse(categoryRepository.save(category));
    }

    // GET ALL WEBSITE CATEGORIES
    @Transactional(readOnly = true)
    public List<CategoryResponseDto> getCategories(
            Long websiteId,
            Authentication authentication
    ) {

        requirePermission(websiteId, authentication, "category.view");

        return categoryRepository
                .findAllByWebsite_IdOrderByNameAsc(websiteId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET MY CATEGORIES
    @Transactional(readOnly = true)
    public List<CategoryResponseDto> getMyCategories(
            Long websiteId,
            Authentication authentication
    ) {

        requirePermission(
                websiteId,
                authentication,
                "category.view"
        );

        Long userId = getUserId(authentication);

        return categoryRepository
                .findAllByWebsite_IdAndCreatedBy_IdOrderByCreatedAtDesc(
                        websiteId,
                        userId
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET CATEGORY BY ID
    @Transactional(readOnly = true)
    public CategoryResponseDto getCategory(
            Long websiteId,
            Long categoryId,
            Authentication authentication
    ) {

        requirePermission(websiteId, authentication, "category.view");

        Category category = findCategory(websiteId, categoryId);

        return mapToResponse(category);
    }

    // UPDATE CATEGORY
    public CategoryResponseDto updateCategory(
            Long websiteId,
            Long categoryId,
            UpdateCategoryRequest request,
            Authentication authentication
    ) {

        Category category = findCategory(websiteId, categoryId);

        authorizeUpdate(
                websiteId,
                category,
                authentication
        );

        String newSlug = generateSlug(request.name());

        if (!category.getSlug().equals(newSlug)
                && categoryRepository.existsByWebsite_IdAndSlugAndIdNot(
                websiteId,
                newSlug,
                categoryId
        )) {
            throw new IllegalArgumentException(
                    "Another category already uses this name"
            );
        }

        category.setName(request.name().trim());
        category.setSlug(newSlug);
        category.setDescription(request.description());

        return mapToResponse(categoryRepository.save(category));
    }

    // APPROVE CATEGORY
    public CategoryResponseDto approveCategory(
            Long websiteId,
            Long categoryId,
            Authentication authentication
    ) {

        requirePermission(websiteId, authentication, "category.review");

        Category category = findCategory(websiteId, categoryId);

        User reviewer = getCurrentUser(authentication);

        if (category.getStatus() != CategoryStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending categories can be approved"
            );
        }

        category.setStatus(CategoryStatus.APPROVED);
        category.setReviewedBy(reviewer);
        category.setReviewedAt(java.time.LocalDateTime.now());
        category.setRejectionReason(null);

        return mapToResponse(categoryRepository.save(category));
    }

    // REJECT CATEGORY
    public CategoryResponseDto rejectCategory(
            Long websiteId,
            Long categoryId,
            ReviewCategoryRequest request,
            Authentication authentication
    ) {

        requirePermission(websiteId, authentication, "category.review");

        if (request.rejectionReason() == null
                || request.rejectionReason().isBlank()) {
            throw new IllegalArgumentException(
                    "Rejection reason is required"
            );
        }

        Category category = findCategory(websiteId, categoryId);

        if (category.getStatus() != CategoryStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending categories can be rejected"
            );
        }

        category.setStatus(CategoryStatus.REJECTED);
        category.setReviewedBy(getCurrentUser(authentication));
        category.setReviewedAt(java.time.LocalDateTime.now());
        category.setRejectionReason(
                request.rejectionReason().trim()
        );

        return mapToResponse(categoryRepository.save(category));
    }

    // DEACTIVATE CATEGORY
    public CategoryResponseDto deactivateCategory(
            Long websiteId,
            Long categoryId,
            Authentication authentication
    ) {

        Category category = findCategory(websiteId, categoryId);

        if (websitePermissionService.hasPermission(
                websiteId,
                authentication,
                "category.delete"
        )) {
            // Authorized to deactivate any category.
        } else {
            boolean ownPermission =
                    websitePermissionService.hasPermission(
                            websiteId,
                            authentication,
                            "category.delete_own"
                    );

            Long userId = getUserId(authentication);

            if (!ownPermission
                    || !category.getCreatedBy().getId().equals(userId)) {
                throw new AccessDeniedException(
                        "You do not have permission to deactivate this category"
                );
            }
        }

        category.setStatus(CategoryStatus.INACTIVE);

        return mapToResponse(categoryRepository.save(category));
    }

    // PUBLIC APPROVED CATEGORIES
    @Transactional(readOnly = true)
    public List<CategoryPublicResponseDto> getPublicCategories(
            Long websiteId
    ) {

        return categoryRepository
                .findAllByWebsite_IdAndStatusOrderByNameAsc(
                        websiteId,
                        CategoryStatus.APPROVED
                )
                .stream()
                .map(this::mapToPublicResponse)
                .toList();
    }

    // PUBLIC CATEGORY BY SLUG
    @Transactional(readOnly = true)
    public CategoryPublicResponseDto getPublicCategory(
            Long websiteId,
            String slug
    ) {

        Category category = categoryRepository
                .findBySlugAndWebsite_IdAndStatus(
                        slug,
                        websiteId,
                        CategoryStatus.APPROVED
                )
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Category not found"
                        )
                );

        return mapToPublicResponse(category);
    }

    // FIND CATEGORY WITH TENANT CHECK
    private Category findCategory(
            Long websiteId,
            Long categoryId
    ) {

        return categoryRepository
                .findByIdAndWebsite_Id(categoryId, websiteId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Category not found in this website"
                        )
                );
    }

    // UPDATE AUTHORIZATION
    private void authorizeUpdate(
            Long websiteId,
            Category category,
            Authentication authentication
    ) {

        if (websitePermissionService.hasPermission(
                websiteId,
                authentication,
                "category.update"
        )) {
            return;
        }

        boolean ownPermission =
                websitePermissionService.hasPermission(
                        websiteId,
                        authentication,
                        "category.update_own"
                );

        Long userId = getUserId(authentication);

        if (!ownPermission
                || !category.getCreatedBy().getId().equals(userId)) {
            throw new AccessDeniedException(
                    "You do not have permission to update this category"
            );
        }
    }

    // GET CURRENT APPLICATION USER
    private User getCurrentUser(Authentication authentication) {

        Long userId = getUserId(authentication);

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found")
                );

        if (!user.isEnabled()) {
            throw new AccessDeniedException(
                    "Your account is disabled"
            );
        }

        return user;
    }

    private Long getUserId(Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal()
                instanceof WebsiteUserIdentity identity)
                || identity.getUserId() == null) {

            throw new AccessDeniedException(
                    "Application user authentication is required"
            );
        }

        return identity.getUserId();
    }

    private Website getWebsite(Long websiteId) {

        return websiteRepository.findById(websiteId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Website not found")
                );
    }

    private void requirePermission(
            Long websiteId,
            Authentication authentication,
            String permission
    ) {

        if (!websitePermissionService.hasPermission(
                websiteId,
                authentication,
                permission
        )) {
            throw new AccessDeniedException(
                    "Missing permission: " + permission
            );
        }
    }

    private String generateSlug(String name) {

        return name.trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }

    private CategoryResponseDto mapToResponse(Category category) {

        return new CategoryResponseDto(
                category.getId(),
                category.getWebsite().getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getCreatedBy().getId(),
                category.getStatus(),
                category.getReviewedBy() != null
                        ? category.getReviewedBy().getId() : null,
                category.getReviewedAt(),
                category.getRejectionReason(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }

    private CategoryPublicResponseDto mapToPublicResponse(
            Category category
    ) {

        return new CategoryPublicResponseDto(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription()
        );
    }
}
