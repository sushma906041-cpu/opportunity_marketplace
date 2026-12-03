package main.java.com.platform.ecom.store.service;


import jakarta.persistence.EntityNotFoundException;
import main.java.com.platform.ecom.auth.entity.User;
import main.java.com.platform.ecom.auth.repository.UserRepository;
import main.java.com.platform.ecom.store.dto.StoreResponseDto;
import main.java.com.platform.ecom.store.dto.StoreUpdateRequestDto;
import main.java.com.platform.ecom.store.entity.Store;
import main.java.com.platform.ecom.store.repository.StoreRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StoreAdminService {

    private final StoreRepository storeRepository;
    private final UserRepository userRepository;

    public StoreAdminService(StoreRepository storeRepository, UserRepository userRepository) {
        this.storeRepository = storeRepository;
        this.userRepository = userRepository;
    }


    public StoreResponseDto getCurrentStore(UserDetails userDetails) {
         String userEmail = userDetails.getUsername();

        User user =  userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        //check if store exist or not
        if (user.getStore() == null) {
            throw new EntityNotFoundException(
                    "No store is assigned to this user"
            );
        }

        return new StoreResponseDto(
                user.getStore().getId(),
                user.getStore().getName(),
                user.getStore().getStoreKey(),
                user.getStore().getSlug(),
                user.getStore().getDomain(),
                user.getStore().getStatus(),
                user.getStore().getCreatedAt(),
                user.getStore().getUpdatedAt()
        );
    }

    public StoreResponseDto updateCurrentStore(
            StoreUpdateRequestDto request,
            UserDetails userDetails) {

        String userEmail = userDetails.getUsername();

        User user =  userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        //getting the store
        Store store = user.getStore();

        //check if store exist or not
        if (user.getStore() == null) {
            throw new EntityNotFoundException(
                    "No store is assigned to this user"
            );
        }

        // Check slug uniqueness, excluding this store
        if (storeRepository.existsBySlugAndIdNot(
                request.slug(), store.getId()
        )) {
            throw new IllegalArgumentException(
                    "Slug already exists"
            );
        }

        // Domain is optional
        String domain = request.domain();

        if (domain != null && domain.isBlank()) {
            domain = null;
        } else if (domain != null) {
            domain = domain.trim().toLowerCase();
        }

        // Check domain only when provided
        if (domain != null &&
                storeRepository.existsByDomainAndIdNot(
                        domain, store.getId()
                )) {

            throw new IllegalArgumentException(
                    "Domain already exists"
            );
        }

        // Update existing store fields
        store.setName(request.name());
        store.setSlug(request.slug());
        store.setDomain(domain);

        Store updatedStore = storeRepository.save(store);
        return new StoreResponseDto(
                updatedStore.getId(),
                updatedStore.getName(),
                updatedStore.getStoreKey(),
               updatedStore.getSlug(),
                updatedStore.getDomain(),
                updatedStore.getStatus(),
                updatedStore.getCreatedAt(),
                updatedStore.getUpdatedAt()
        );
    }
}
