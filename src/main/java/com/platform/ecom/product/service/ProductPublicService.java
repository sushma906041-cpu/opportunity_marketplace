package main.java.com.platform.ecom.product.service;

import jakarta.persistence.EntityNotFoundException;
import main.java.com.platform.ecom.category.entity.Category;
import main.java.com.platform.ecom.category.repository.CategoryRepository;
import main.java.com.platform.ecom.product.dto.ProductPublicResponseDto;
import main.java.com.platform.ecom.product.entity.Product;
import main.java.com.platform.ecom.product.entity.ProductImage;
import main.java.com.platform.ecom.product.repository.ProductRepository;
import main.java.com.platform.ecom.store.entity.Store;
import main.java.com.platform.ecom.store.entity.StoreStatus;
import main.java.com.platform.ecom.store.repository.StoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductPublicService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final StoreRepository storeRepository;

    public ProductPublicService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            StoreRepository storeRepository
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.storeRepository = storeRepository;
    }


    // GET ALL ACTIVE PRODUCTS OF A STORE
    public List<ProductPublicResponseDto> getStoreProducts(
            String storeKey,
            String search
    ) {

        Store store = getActiveStore(storeKey);

        List<Product> products;

        if (search != null && !search.isBlank()) {

            products = productRepository.searchStoreProducts(
                    store.getId(),
                    search.trim()
            );

        } else {

            products = productRepository
                    .findAllByStore_IdAndActiveTrueOrderByCreatedAtDesc(
                            store.getId()
                    );
        }

        return products.stream()
                .map(this::mapToPublicResponse)
                .toList();
    }


    // GET ONE PRODUCT BY SLUG
    public ProductPublicResponseDto getProductBySlug(
            String storeKey,
            String slug
    ) {

        Store store = getActiveStore(storeKey);

        Product product = productRepository
                .findByStore_IdAndSlugAndActiveTrue(
                        store.getId(),
                        slug
                )
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Product not found"
                        )
                );

        // Do not expose products in inactive categories.
        if (!product.getCategory().isActive()) {
            throw new EntityNotFoundException(
                    "Product not found"
            );
        }

        return mapToPublicResponse(product);
    }


    // GET ACTIVE PRODUCTS BY CATEGORY SLUG
    public List<ProductPublicResponseDto> getProductsByCategory(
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
                        new EntityNotFoundException(
                                "Category not found"
                        )
                );

        List<Product> products = productRepository
                .findAllByStore_IdAndCategory_IdAndActiveTrueOrderByCreatedAtDesc(
                        store.getId(),
                        category.getId()
                );

        return products.stream()
                .map(this::mapToPublicResponse)
                .toList();
    }


    // RESOLVE STORE USING PUBLIC STORE KEY
    private Store getActiveStore(String storeKey) {

        Store store = storeRepository.findByStoreKey(storeKey)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Store not found"
                        )
                );

        if (store.getStatus() != StoreStatus.ACTIVE) {
            throw new EntityNotFoundException(
                    "Store not found"
            );
        }

        return store;
    }


    // MAP PRODUCT TO PUBLIC RESPONSE
    private ProductPublicResponseDto mapToPublicResponse(
            Product product
    ) {

        List<String> imageUrls = product.getImages()
                .stream()
                .map(ProductImage::getImageUrl)
                .toList();

        return new ProductPublicResponseDto(
                product.getId(),
                product.getName(),
                product.getSlug(),
                product.getDescription(),
                product.getPrice(),
                product.getCompareAtPrice(),
                imageUrls,
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.isFeatured()
        );
    }
}
