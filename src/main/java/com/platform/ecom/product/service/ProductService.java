package main.java.com.platform.ecom.product.service;

import jakarta.persistence.EntityNotFoundException;
import main.java.com.platform.ecom.auth.entity.Role;
import main.java.com.platform.ecom.auth.entity.User;
import main.java.com.platform.ecom.auth.repository.UserRepository;
import main.java.com.platform.ecom.category.entity.Category;
import main.java.com.platform.ecom.category.repository.CategoryRepository;
import main.java.com.platform.ecom.product.dto.ProductRequestDto;
import main.java.com.platform.ecom.product.dto.ProductResponseDto;
import main.java.com.platform.ecom.product.dto.ProductUpdateDto;
import main.java.com.platform.ecom.product.entity.Product;
import main.java.com.platform.ecom.product.entity.ProductImage;
import main.java.com.platform.ecom.product.repository.ProductRepository;
import main.java.com.platform.ecom.store.entity.Store;
import main.java.com.platform.ecom.store.entity.StoreStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    // CREATE PRODUCT
    @Transactional
    public ProductResponseDto createProduct(
            ProductRequestDto request,
            UserDetails userDetails
    ) {

        Store store = getActiveStore(getCurrentStoreAdmin(userDetails));

        validatePrice(request.price(), request.compareAtPrice());

        Category category = getValidCategory(
                request.categoryId(),
                store.getId()
        );

        String slug = generateSlug(request.name());

        if (productRepository.existsByStore_IdAndSku(
                store.getId(), request.sku().trim()
        )) {
            throw new IllegalArgumentException(
                    "Product SKU already exists in your store"
            );
        }

        if (productRepository.existsByStore_IdAndSlug(
                store.getId(), slug
        )) {
            throw new IllegalArgumentException(
                    "A product with this name already exists in your store"
            );
        }

        Product product = new Product();

        product.setStore(store);
        product.setCategory(category);
        product.setName(request.name().trim());
        product.setSlug(slug);
        product.setSku(request.sku().trim());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setCompareAtPrice(request.compareAtPrice());
        product.setFeatured(Boolean.TRUE.equals(request.featured()));
        product.setActive(true);

        addImages(product, request.imageUrls());

        Product saved = productRepository.save(product);

        return mapToResponse(saved);
    }


    // GET ALL PRODUCTS OF CURRENT STORE
    @Transactional(readOnly = true)
    public List<ProductResponseDto> getAllProducts(
            UserDetails userDetails
    ) {

        Store store = getActiveStore(getCurrentStoreAdmin(userDetails));

        return productRepository
                .findAllByStore_IdOrderByCreatedAtDesc(store.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    // GET PRODUCT BY ID
    @Transactional(readOnly = true)
    public ProductResponseDto getProductById(
            Long productId,
            UserDetails userDetails
    ) {

        Store store = getActiveStore(getCurrentStoreAdmin(userDetails));

        Product product = findStoreProduct(
                productId,
                store.getId()
        );

        return mapToResponse(product);
    }


    // UPDATE PRODUCT
    @Transactional
    public ProductResponseDto updateProduct(
            Long productId,
            ProductUpdateDto request,
            UserDetails userDetails
    ) {

        Store store = getActiveStore(getCurrentStoreAdmin(userDetails));

        Product product = findStoreProduct(
                productId,
                store.getId()
        );

        validatePrice(request.price(), request.compareAtPrice());

        Category category = getValidCategory(
                request.categoryId(),
                store.getId()
        );

        String newSlug = generateSlug(request.name());
        String newSku = request.sku().trim();

        if (!product.getSku().equals(newSku)
                && productRepository.existsByStore_IdAndSkuAndIdNot(
                store.getId(), newSku, productId
        )) {
            throw new IllegalArgumentException(
                    "Another product already uses this SKU"
            );
        }

        if (!product.getSlug().equals(newSlug)
                && productRepository.existsByStore_IdAndSlugAndIdNot(
                store.getId(), newSlug, productId
        )) {
            throw new IllegalArgumentException(
                    "Another product already uses this name"
            );
        }

        product.setName(request.name().trim());
        product.setSlug(newSlug);
        product.setSku(newSku);
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setCompareAtPrice(request.compareAtPrice());
        product.setCategory(category);

        if (request.active() != null) {
            product.setActive(request.active());
        }

        if (request.featured() != null) {
            product.setFeatured(request.featured());
        }

        // This update replaces the complete image gallery.
        product.removeImages();
        addImages(product, request.imageUrls());

        return mapToResponse(productRepository.save(product));
    }


    // SOFT DELETE PRODUCT
    @Transactional
    public void deleteProduct(
            Long productId,
            UserDetails userDetails
    ) {

        Store store = getActiveStore(getCurrentStoreAdmin(userDetails));

        Product product = findStoreProduct(
                productId,
                store.getId()
        );

        product.setActive(false);

        productRepository.save(product);
    }


    // GET CATEGORY ONLY IF IT BELONGS TO CURRENT STORE
    @Transactional
    private Category getValidCategory(
            Long categoryId,
            Long storeId
    ) {

        Category category = categoryRepository
                .findByIdAndStore_Id(categoryId, storeId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Category not found in your store"
                        )
                );

        if (!category.isActive()) {
            throw new IllegalStateException(
                    "Cannot assign product to an inactive category"
            );
        }

        return category;
    }


    // ADD PRODUCT IMAGES
    @Transactional
    private void addImages(
            Product product,
            List<String> imageUrls
    ) {

        for (int i = 0; i < imageUrls.size(); i++) {

            ProductImage image = new ProductImage();

            image.setImageUrl(imageUrls.get(i).trim());
            image.setDisplayOrder(i);
            image.setPrimaryImage(i == 0);

            product.addImage(image);
        }
    }


    // FIND PRODUCT WITH OWNERSHIP CHECK
    @Transactional
    private Product findStoreProduct(
            Long productId,
            Long storeId
    ) {

        return productRepository
                .findByIdAndStore_Id(productId, storeId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Product not found in your store"
                        )
                );
    }


    // GET CURRENT STORE ADMIN
    @Transactional
    private User getCurrentStoreAdmin(UserDetails userDetails) {

        User user = userRepository.findByEmail(
                userDetails.getUsername()
        ).orElseThrow(() ->
                new EntityNotFoundException("User not found")
        );

        if (!user.isEnabled()) {
            throw new IllegalStateException("Account is disabled");
        }

        if (user.getRole() != Role.STORE_ADMIN) {
            throw new IllegalStateException(
                    "Only store admins can manage products"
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
    @Transactional
    private Store getActiveStore(User user) {

        Store store = user.getStore();

        if (store.getStatus() != StoreStatus.ACTIVE) {
            throw new IllegalStateException("Store is inactive");
        }

        return store;
    }


    // PRICE VALIDATION
    @Transactional
    private void validatePrice(
            BigDecimal price,
            BigDecimal compareAtPrice
    ) {

        if (compareAtPrice != null
                && compareAtPrice.compareTo(price) < 0) {
            throw new IllegalArgumentException(
                    "Compare-at price must be greater than or equal to selling price"
            );
        }
    }


    // GENERATE SLUG
    @Transactional
    private String generateSlug(String name) {

        return name.trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }


    // MAP ENTITY TO DTO
    @Transactional
    private ProductResponseDto mapToResponse(Product product) {

        List<String> imageUrls = product.getImages()
                .stream()
                .map(ProductImage::getImageUrl)
                .toList();

        return new ProductResponseDto(
                product.getId(),
                product.getName(),
                product.getSlug(),
                product.getSku(),
                product.getDescription(),
                product.getPrice(),
                product.getCompareAtPrice(),
                imageUrls,
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.isActive(),
                product.isFeatured(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
