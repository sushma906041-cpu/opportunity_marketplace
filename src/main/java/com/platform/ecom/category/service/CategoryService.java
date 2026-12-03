package main.java.com.platform.ecom.category.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import main.java.com.platform.ecom.auth.entity.Role;
import main.java.com.platform.ecom.auth.entity.User;
import main.java.com.platform.ecom.auth.repository.UserRepository;
import main.java.com.platform.ecom.category.dto.CategoryRequestDto;
import main.java.com.platform.ecom.category.dto.CategoryResponseDto;
import main.java.com.platform.ecom.category.dto.CategoryUpdateDto;
import main.java.com.platform.ecom.category.entity.Category;
import main.java.com.platform.ecom.category.repository.CategoryRepository;
import main.java.com.platform.ecom.store.entity.Store;
import main.java.com.platform.ecom.store.entity.StoreStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
@PreAuthorize("hasAuthority('ROLE_STORE_ADMIN')")
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CategoryService(CategoryRepository categoryRepository, UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    // CREATE CATEGORY
    public CategoryResponseDto createCategory(
            CategoryRequestDto request,
            UserDetails userDetails
    ) {

        User user = getCurrentStoreAdmin(userDetails);
        Store store = getActiveStore(user);

        String slug = generateSlug(request.name());

        // Prevent duplicate category slug inside the same store
        if (categoryRepository.existsByStore_IdAndSlug(
                store.getId(), slug
        )) {
            throw new IllegalArgumentException(
                    "A category with this name already exists"
            );
        }

        Category category = new Category();

        category.setName(request.name().trim());
        category.setSlug(slug);
        category.setDescription(request.description());
        category.setStore(store);
        category.setActive(true);

        Category savedCategory = categoryRepository.save(category);

        return mapToResponse(savedCategory);
    }


    // GET ALL CATEGORIES OF CURRENT STORE
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<CategoryResponseDto> getAllCategories(
            UserDetails userDetails
    ) {

        User user = getCurrentStoreAdmin(userDetails);
        Store store = getActiveStore(user);

        return categoryRepository
                .findAllByStore_IdOrderByNameAsc(store.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    // GET CATEGORY BY ID
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public CategoryResponseDto getCategoryById(
            Long categoryId,
            UserDetails userDetails
    ) {

        User user = getCurrentStoreAdmin(userDetails);
        Store store = getActiveStore(user);

        Category category = findCategory(
                categoryId,
                store.getId()
        );

        return mapToResponse(category);
    }


    // UPDATE CATEGORY
    public CategoryResponseDto updateCategory(
            Long categoryId,
            CategoryUpdateDto request,
            UserDetails userDetails
    ) {

        User user = getCurrentStoreAdmin(userDetails);
        Store store = getActiveStore(user);

        Category category = findCategory(
                categoryId,
                store.getId()
        );

        String newSlug = generateSlug(request.name());

        // Check slug uniqueness only if the slug has changed
        if (!category.getSlug().equals(newSlug)
                && categoryRepository.existsByStore_IdAndSlugAndIdNot(
                store.getId(),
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

        if (request.active() != null) {
            category.setActive(request.active());
        }

        Category updatedCategory = categoryRepository.save(category);

        return mapToResponse(updatedCategory);
    }


    // DELETE CATEGORY (SOFT DELETE)
    public void deleteCategory(
            Long categoryId,
            UserDetails userDetails
    ) {

        User user = getCurrentStoreAdmin(userDetails);
        Store store = getActiveStore(user);

        Category category = findCategory(
                categoryId,
                store.getId()
        );

        // Keep database records intact.
        // Products and previous orders may reference this category.
        category.setActive(false);

        categoryRepository.save(category);
    }


    // FIND CATEGORY WITH STORE OWNERSHIP CHECK
    private Category findCategory(
            Long categoryId,
            Long storeId
    ) {

        return categoryRepository
                .findByIdAndStore_Id(categoryId, storeId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Category not found in your store"
                        )
                );
    }


    // GET CURRENT STORE ADMIN FROM DATABASE
    private User getCurrentStoreAdmin(UserDetails userDetails) {

        User user = userRepository.findByEmail(
                userDetails.getUsername()
        ).orElseThrow(() ->
                new EntityNotFoundException("User not found")
        );

        if (!user.isEnabled()) {
            throw new IllegalStateException(
                    "Your account is disabled"
            );
        }

        if (user.getRole() != Role.STORE_ADMIN) {
            throw new IllegalStateException(
                    "Only store admins can manage categories"
            );
        }

        if (user.getStore() == null) {
            throw new IllegalStateException(
                    "No store is assigned to this account"
            );
        }

        return user;
    }


    // CHECK STORE STATUS
    private Store getActiveStore(User user) {

        Store store = user.getStore();

        if (store.getStatus() != StoreStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Your store is currently inactive"
            );
        }

        return store;
    }


    // GENERATE URL-FRIENDLY SLUG
    private String generateSlug(String name) {

        return name.trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }


    // ENTITY TO RESPONSE DTO
    private CategoryResponseDto mapToResponse(Category category) {

        return new CategoryResponseDto(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.isActive(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}
