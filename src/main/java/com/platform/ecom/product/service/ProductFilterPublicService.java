package main.java.com.platform.ecom.product.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import main.java.com.platform.ecom.category.repository.CategoryRepository;
import main.java.com.platform.ecom.product.dto.ProductFilterPublicResponseDto;
import main.java.com.platform.ecom.product.entity.Product;
import main.java.com.platform.ecom.product.entity.ProductImage;
import main.java.com.platform.ecom.product.repository.ProductRepository;
import main.java.com.platform.ecom.store.entity.Store;
import main.java.com.platform.ecom.store.entity.StoreStatus;
import main.java.com.platform.ecom.store.repository.StoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductFilterPublicService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final StoreRepository storeRepository;

    public List<ProductFilterPublicResponseDto> filterProducts(
            String storeKey,
            String categorySlug,
            String search,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean featured
    ) {

        Store store = getActiveStore(storeKey);

        // Validate the category belongs to this store and is active.
        if (categorySlug != null && !categorySlug.isBlank()) {

            categoryRepository
                    .findByStore_IdAndSlugAndActiveTrue(
                            store.getId(),
                            categorySlug
                    )
                    .orElseThrow(() ->
                            new EntityNotFoundException("Category not found")
                    );

        } else {
            categorySlug = null;
        }

        // Validate price range.
        if (minPrice != null && minPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Minimum price cannot be negative"
            );
        }

        if (maxPrice != null && maxPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Maximum price cannot be negative"
            );
        }

        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException(
                    "Minimum price cannot exceed maximum price"
            );
        }

        if (search != null && search.isBlank()) {
            search = null;
        }

        List<Product> products = productRepository.filterPublicProducts(
                store.getId(),
                categorySlug,
                search,
                minPrice,
                maxPrice,
                featured
        );

        return products.stream()
                .map(this::mapToDto)
                .toList();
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

    private ProductFilterPublicResponseDto mapToDto(Product product) {

        List<String> imageUrls = product.getImages()
                .stream()
                .sorted((a, b) ->
                        Integer.compare(
                                a.getDisplayOrder(),
                                b.getDisplayOrder()
                        )
                )
                .map(ProductImage::getImageUrl)
                .toList();

        return new ProductFilterPublicResponseDto(
                product.getId(),
                product.getName(),
                product.getSlug(),
                product.getDescription(),
                product.getPrice(),
                product.getCompareAtPrice(),
                imageUrls,
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getCategory().getSlug(),
                product.isFeatured()
        );
    }
}
