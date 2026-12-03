package main.java.com.platform.ecom.inventory.service;

import jakarta.persistence.EntityNotFoundException;
import main.java.com.platform.ecom.auth.entity.Role;
import main.java.com.platform.ecom.auth.entity.User;
import main.java.com.platform.ecom.auth.repository.UserRepository;
import main.java.com.platform.ecom.inventory.dto.InventoryCreateDto;
import main.java.com.platform.ecom.inventory.dto.InventoryResponseDto;
import main.java.com.platform.ecom.inventory.dto.StockAdjustmentDto;
import main.java.com.platform.ecom.inventory.entity.Inventory;
import main.java.com.platform.ecom.inventory.repository.InventoryRepository;
import main.java.com.platform.ecom.product.entity.Product;
import main.java.com.platform.ecom.product.repository.ProductRepository;
import main.java.com.platform.ecom.store.entity.Store;
import main.java.com.platform.ecom.store.entity.StoreStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@PreAuthorize("hasAuthority('ROLE_STORE_ADMIN')")
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public InventoryService(
            InventoryRepository inventoryRepository,
            ProductRepository productRepository,
            UserRepository userRepository
    ) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }


    // CREATE INVENTORY FOR A PRODUCT
    public InventoryResponseDto createInventory(
            Long productId,
            InventoryCreateDto request,
            UserDetails userDetails
    ) {

        Store store = getActiveStore(getCurrentStoreAdmin(userDetails));

        Product product = getStoreProduct(productId, store.getId());

        if (inventoryRepository.existsByProduct_Id(productId)) {
            throw new IllegalStateException(
                    "Inventory already exists for this product"
            );
        }

        Inventory inventory = new Inventory();

        inventory.setProduct(product);
        inventory.setQuantity(request.initialQuantity());
        inventory.setReservedQuantity(0);
        inventory.setLowStockThreshold(request.lowStockThreshold());

        Inventory saved = inventoryRepository.save(inventory);

        return mapToResponse(saved);
    }


    // GET INVENTORY FOR A PRODUCT
    @Transactional(readOnly = true)
    public InventoryResponseDto getInventory(
            Long productId,
            UserDetails userDetails
    ) {

        Store store = getActiveStore(getCurrentStoreAdmin(userDetails));

        // Confirm that the product belongs to this store
        getStoreProduct(productId, store.getId());

        Inventory inventory = inventoryRepository
                .findByProduct_IdAndProduct_Store_Id(
                        productId,
                        store.getId()
                )
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Inventory not found for this product"
                        )
                );

        return mapToResponse(inventory);
    }


    // ADJUST PRODUCT STOCK
    public InventoryResponseDto adjustStock(
            Long productId,
            StockAdjustmentDto request,
            UserDetails userDetails
    ) {

        Store store = getActiveStore(getCurrentStoreAdmin(userDetails));

        // Lock the inventory row to avoid concurrent stock updates
        Inventory inventory = inventoryRepository
                .findByProductAndStoreForUpdate(
                        productId,
                        store.getId()
                )
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Inventory not found for this product"
                        )
                );

        int currentQuantity = inventory.getQuantity();
        int newQuantity;

        try {
            newQuantity = Math.addExact(
                    currentQuantity,
                    request.quantityChange()
            );
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException(
                    "Stock quantity is outside the supported range"
            );
        }

        if (newQuantity < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot become negative"
            );
        }

        if (newQuantity < inventory.getReservedQuantity()) {
            throw new IllegalArgumentException(
                    "Stock cannot be reduced below reserved quantity"
            );
        }

        inventory.setQuantity(newQuantity);

        Inventory saved = inventoryRepository.save(inventory);

        return mapToResponse(saved);
    }


    // FIND PRODUCT ONLY INSIDE CURRENT STORE
    private Product getStoreProduct(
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
                    "Only store admins can manage inventory"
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
                    "Your store is inactive"
            );
        }

        return store;
    }


    // MAP INVENTORY TO RESPONSE DTO
    private InventoryResponseDto mapToResponse(
            Inventory inventory
    ) {

        return new InventoryResponseDto(
                inventory.getId(),
                inventory.getProduct().getId(),
                inventory.getProduct().getName(),
                inventory.getQuantity(),
                inventory.getReservedQuantity(),
                inventory.getAvailableQuantity(),
                inventory.getLowStockThreshold(),
                inventory.isLowStock(),
                inventory.getUpdatedAt()
        );
    }
}

