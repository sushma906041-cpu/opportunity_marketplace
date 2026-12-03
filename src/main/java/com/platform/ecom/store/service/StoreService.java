package main.java.com.platform.ecom.store.service;

import jakarta.persistence.EntityNotFoundException;
import main.java.com.platform.ecom.auth.entity.Role;
import main.java.com.platform.ecom.auth.entity.User;
import main.java.com.platform.ecom.auth.repository.UserRepository;
import main.java.com.platform.ecom.store.dto.StoreCreateRequestDto;
import main.java.com.platform.ecom.store.dto.StoreResponseDto;
import main.java.com.platform.ecom.store.dto.StoreStatusUpdateDto;
import main.java.com.platform.ecom.store.dto.StoreUpdateRequestDto;
import main.java.com.platform.ecom.store.entity.Store;
import main.java.com.platform.ecom.store.repository.StoreRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class StoreService {

    private final StoreRepository storeRepository;
    private final UserRepository userRepository;

    public StoreService(
            StoreRepository storeRepository,
            UserRepository userRepository
    ) {
        this.storeRepository = storeRepository;
        this.userRepository = userRepository;
    }

    // Reusable platform admin verification
    private User verifyPlatformAdmin(UserDetails userDetails) {

        System.out.println("STEP 3: Looking for owner: " + userDetails.getUsername());
        User admin = userRepository.findByEmail(
                userDetails.getUsername()
        ).orElseThrow(() ->
                new UsernameNotFoundException("User not found")
        );

        System.out.println("STEP 4: Owner found: " + admin.getEmail());
        System.out.println("Owner enabled: " + admin.isEnabled());
        System.out.println("Owner current role: " + admin.getRole());
        System.out.println("Owner current store: " + admin.getStore());

        if (!admin.isEnabled() ||
                admin.getRole() != Role.PLATFORM_ADMIN) {

            throw new AccessDeniedException(
                    "Only platform admins can manage stores"
            );
        }

        return admin;
    }

    // Convert Store entity into response DTO
    private StoreResponseDto toResponse(Store store) {

        return new StoreResponseDto(
                store.getId(),
                store.getName(),
                store.getStoreKey(),
                store.getSlug(),
                store.getDomain(),
                store.getStatus(),
                store.getCreatedAt(),
                store.getUpdatedAt()
        );
    }

    // Optional domain normalization
    private String normalizeDomain(String domain) {

        if (domain == null || domain.isBlank()) {
            return null;
        }

        return domain.trim().toLowerCase();
    }

    // CREATE STORE
    @Transactional
    public StoreResponseDto createStore(
            StoreCreateRequestDto request,
            UserDetails userDetails
    ) {

        verifyPlatformAdmin(userDetails);

        System.out.println("Platform admin verifie... ");

        // Check slug uniqueness
        if (storeRepository.existsBySlug(request.slug())) {
            throw new IllegalArgumentException(
                    "Slug already exists"
            );
        }

        // Domain is optional
        String domain = normalizeDomain(request.domain());

        if (domain != null &&
                storeRepository.existsByDomain(domain)) {

            throw new IllegalArgumentException(
                    "Domain already exists"
            );
        }
        System.out.println("STEP 3: Looking for owner: " + request.ownerEmail());

        // Find store owner
        User owner = userRepository.findByEmail(
                request.ownerEmail()
        ).orElseThrow(() ->
                new UsernameNotFoundException(
                        "Store owner not found"
                )
        );

        if (!owner.isEnabled()) {
            throw new IllegalStateException(
                    "Store owner account is disabled"
            );
        }

        if (owner.getRole() != Role.STORE_ADMIN){
            throw new RuntimeException("Store can created only for store admin");
        }

        if (owner.getStore() != null) {
            throw new IllegalStateException(
                    "User already belongs to a store"
            );
        }

        System.out.println("STEP 4: Owner found: " + owner.getEmail());
        System.out.println("Owner enabled: " + owner.isEnabled());
        System.out.println("Owner current role: " + owner.getRole());
        System.out.println("Owner current store: " + owner.getStore());


        // Create store
        Store store = new Store();

        store.setName(request.name());
        store.setSlug(request.slug());
        store.setDomain(domain);

        // Save store
        Store savedStore = storeRepository.save(store);

        // Assign owner to store
        owner.setStore(savedStore);
        owner.setRole(Role.STORE_ADMIN);

        userRepository.save(owner);

        return toResponse(savedStore);
    }

    // GET ALL STORES
    public List<StoreResponseDto> getAllStores(
            UserDetails userDetails
    ) {

        verifyPlatformAdmin(userDetails);

        List<Store> stores = storeRepository.findAll();

        List<StoreResponseDto> responseStore = new ArrayList<>();

        for (Store store : stores) {
            responseStore.add(toResponse(store));
        }

        return responseStore;
    }

    // GET STORE BY ID
    public StoreResponseDto getStoreById(
            Long id,
            UserDetails userDetails
    ) {

        verifyPlatformAdmin(userDetails);

        Store savedStore = storeRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Store does not exist"
                        )
                );

        return toResponse(savedStore);
    }

    // UPDATE STORE DETAILS
    @Transactional
    public StoreResponseDto updateStore(
            Long id,
            StoreUpdateRequestDto request,
            UserDetails userDetails
    ) {

        verifyPlatformAdmin(userDetails);

        Store store = storeRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Store does not exist"
                        )
                );

        // Check slug uniqueness, excluding current store
        if (storeRepository.existsBySlugAndIdNot(
                request.slug(), id
        )) {
            throw new IllegalArgumentException(
                    "Slug already exists"
            );
        }

        String domain = normalizeDomain(request.domain());

        // Check domain only when provided
        if (domain != null &&
                storeRepository.existsByDomainAndIdNot(
                        domain, id
                )) {

            throw new IllegalArgumentException(
                    "Domain already exists"
            );
        }

        store.setName(request.name());
        store.setSlug(request.slug());
        store.setDomain(domain);

        Store updatedStore = storeRepository.save(store);

        return toResponse(updatedStore);
    }

    // UPDATE STORE STATUS
    @Transactional
    public StoreResponseDto updateStoreStatus(
            Long id,
            StoreStatusUpdateDto request,
            UserDetails userDetails
    ) {

        verifyPlatformAdmin(userDetails);

        Store store = storeRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Store does not exist"
                        )
                );

        store.setStatus(request.status());

        Store updatedStore = storeRepository.save(store);

        return toResponse(updatedStore);
    }
}