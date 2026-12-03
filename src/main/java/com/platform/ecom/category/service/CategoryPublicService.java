package main.java.com.platform.ecom.category.service;


import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import main.java.com.platform.ecom.category.dto.CategoryPublicResponseDto;
import main.java.com.platform.ecom.category.entity.Category;
import main.java.com.platform.ecom.category.repository.CategoryRepository;
import main.java.com.platform.ecom.store.entity.Store;
import main.java.com.platform.ecom.store.entity.StoreStatus;
import main.java.com.platform.ecom.store.repository.StoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryPublicService {

    private final CategoryRepository categoryRepository;
    private final StoreRepository storeRepository;

    // Get all active categories of a store
    public List<CategoryPublicResponseDto> getCategories(String storeKey) {

        Store store = getActiveStore(storeKey);

        return categoryRepository
                .findAllByStore_IdAndActiveTrueOrderByNameAsc(store.getId())
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    // Get one category using its slug
    public CategoryPublicResponseDto getCategory(
            String storeKey,
            String categorySlug
    ) {

        Store store = getActiveStore(storeKey);

        Category category = categoryRepository
                .findByStore_IdAndSlugAndActiveTrue(
                        store.getId(),
                        categorySlug
                )
                .orElseThrow(() ->
                        new EntityNotFoundException("Category not found")
                );

        return mapToDto(category);
    }

    private Store getActiveStore(String storeKey) {

        Store store = storeRepository.findByStoreKey(storeKey)
                .orElseThrow(() ->
                        new EntityNotFoundException("Store not found")
                );

        if (store.getStatus() != StoreStatus.ACTIVE) {
            throw new EntityNotFoundException("Store is not available");
        }

        return store;
    }

    private CategoryPublicResponseDto mapToDto(Category category) {

        return new CategoryPublicResponseDto(
                category.getId(),
                category.getName(),
                category.getSlug()
        );
    }
}
