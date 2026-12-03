package main.java.com.platform.ecom.store.service;

import jakarta.persistence.EntityNotFoundException;
import main.java.com.platform.ecom.store.dto.StorePublicResponseDto;
import main.java.com.platform.ecom.store.entity.Store;
import main.java.com.platform.ecom.store.entity.StoreStatus;
import main.java.com.platform.ecom.store.repository.StoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StoreResolutionService {
    private final StoreRepository storeRepository;

    public StoreResolutionService(StoreRepository storeRepository) {
        this.storeRepository = storeRepository;
    }

    public StorePublicResponseDto resolveStore(String storeKey) {

      Store store =  storeRepository.findByStoreKey(storeKey)
              .orElseThrow( () ->
                      new RuntimeException("Store key not exist"));

        // Only active stores should be publicly accessible
        if (store.getStatus() != StoreStatus.ACTIVE) {
            throw new EntityNotFoundException(
                    "Store is currently unavailable"
            );
        }

        return new StorePublicResponseDto(
                store.getStoreKey(),
                store.getName(),
                store.getSlug(),
                store.getDomain()
        );
    }
}
