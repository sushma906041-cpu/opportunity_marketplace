package main.java.com.platform.ecom.inventory.service;


import jakarta.persistence.EntityNotFoundException;
import main.java.com.platform.ecom.inventory.dto.InventoryPublicResponseDto;
import main.java.com.platform.ecom.inventory.entity.Inventory;
import main.java.com.platform.ecom.inventory.repository.InventoryRepository;
import main.java.com.platform.ecom.product.entity.Product;
import main.java.com.platform.ecom.product.repository.ProductRepository;
import main.java.com.platform.ecom.store.entity.Store;
import main.java.com.platform.ecom.store.entity.StoreStatus;
import main.java.com.platform.ecom.store.repository.StoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class InventoryPublicService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final StoreRepository storeRepository;

    public InventoryPublicService(
            InventoryRepository inventoryRepository,
            ProductRepository productRepository,
            StoreRepository storeRepository
    ) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.storeRepository = storeRepository;
    }


    // CHECK PRODUCT AVAILABILITY FOR A STORE
    public InventoryPublicResponseDto checkAvailability(
            String storeKey,
            String productSlug
    ) {

        // Resolve store
        Store store = storeRepository.findByStoreKey(storeKey)
                .orElseThrow(() ->
                        new EntityNotFoundException("Store not found")
                );

        if (store.getStatus() != StoreStatus.ACTIVE) {
            throw new EntityNotFoundException("Store not found");
        }

        // Resolve product within this store
        Product product = productRepository
                .findByStore_IdAndSlugAndActiveTrue(
                        store.getId(),
                        productSlug
                )
                .orElseThrow(() ->
                        new EntityNotFoundException("Product not found")
                );

        if (!product.getCategory().isActive()) {
            throw new EntityNotFoundException("Product not found");
        }

        // Find inventory
        Inventory inventory = inventoryRepository
                .findByProduct_Id(product.getId())
                .orElse(null);

        // Inventory not initialized means unavailable
        if (inventory == null) {
            return new InventoryPublicResponseDto(
                    product.getSlug(),
                    false,
                    0
            );
        }

        int availableQuantity = inventory.getAvailableQuantity();

        return new InventoryPublicResponseDto(
                product.getSlug(),
                availableQuantity > 0,
                availableQuantity
        );
    }
}
