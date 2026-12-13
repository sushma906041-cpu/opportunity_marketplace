package com.platform.ecom.website_owner.service;

import com.platform.ecom.website_owner.dto.RegisterWebsiteOwnerRequest;
import com.platform.ecom.website_owner.dto.UpdateWebsiteOwnerRequest;
import com.platform.ecom.website_owner.dto.UpdateWebsiteOwnerStatusRequest;
import com.platform.ecom.website_owner.dto.WebsiteOwnerResponse;
import com.platform.ecom.website_owner.entity.WebsiteOwner;
import com.platform.ecom.website_owner.repository.WebsiteOwnerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WebsiteOwnerServiceImpl implements WebsiteOwnerService{

    private final WebsiteOwnerRepository ownerRepository;
    private final PasswordEncoder passwordEncoder;

    public WebsiteOwnerServiceImpl(
            WebsiteOwnerRepository ownerRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.ownerRepository = ownerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public WebsiteOwnerResponse registerOwner(
            RegisterWebsiteOwnerRequest request
    ) {

        String email = normalizeEmail(request.email());

        if (ownerRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "An account with this email already exists."
            );
        }

        WebsiteOwner owner = new WebsiteOwner();

        owner.setName(request.name().trim());
        owner.setEmail(email);
        owner.setPassword(passwordEncoder.encode(request.password()));

        // Account is created, but email verification is a future step.
        owner.setEnabled(true);
        owner.setEmailVerified(false);

        WebsiteOwner saved = ownerRepository.save(owner);

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WebsiteOwnerResponse> getAllOwners() {

        return ownerRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public WebsiteOwnerResponse getOwnerById(Long id) {

        WebsiteOwner owner = findOwner(id);

        return mapToResponse(owner);
    }

    @Override
    @Transactional(readOnly = true)
    public WebsiteOwnerResponse getOwnerByEmail(String email) {

        WebsiteOwner owner = ownerRepository
                .findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Website owner not found."
                ));

        return mapToResponse(owner);
    }

    @Override
    public WebsiteOwnerResponse updateOwner(
            Long id,
            UpdateWebsiteOwnerRequest request
    ) {

        WebsiteOwner owner = findOwner(id);

        String email = normalizeEmail(request.email());

        ownerRepository.findByEmail(email)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException(
                            "This email is already used by another owner."
                    );
                });

        owner.setName(request.name().trim());
        owner.setEmail(email);

        return mapToResponse(ownerRepository.save(owner));
    }

    @Override
    public WebsiteOwnerResponse updateOwnerStatus(
            Long id,
            UpdateWebsiteOwnerStatusRequest request
    ) {

        WebsiteOwner owner = findOwner(id);

        owner.setEnabled(request.enabled());

        return mapToResponse(ownerRepository.save(owner));
    }

    @Override
    public void deactivateOwner(Long id) {

        WebsiteOwner owner = findOwner(id);

        owner.setEnabled(false);

        ownerRepository.save(owner);
    }

    private WebsiteOwner findOwner(Long id) {

        return ownerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Website owner not found with ID: " + id
                ));
    }

    private WebsiteOwnerResponse mapToResponse(WebsiteOwner owner) {

        return new WebsiteOwnerResponse(
                owner.getId(),
                owner.getName(),
                owner.getEmail(),
                owner.isEnabled(),
                owner.isEmailVerified(),
                owner.getCreatedAt(),
                owner.getUpdatedAt()
        );
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
