package com.platform.ecom.website_developer.service;

import com.platform.ecom.platform.repository.PlatformOwnerRepository;


import com.platform.ecom.website_developer.dto.CreateDeveloperRequest;
import com.platform.ecom.website_developer.dto.DeveloperResponse;
import com.platform.ecom.website_developer.dto.UpdateDeveloperRequest;
import com.platform.ecom.website_developer.dto.UpdateDeveloperStatusRequest;
import com.platform.ecom.website_developer.entity.DeveloperStatus;
import com.platform.ecom.website_developer.entity.WebsiteDeveloper;
import com.platform.ecom.website_developer.repository.WebsiteDeveloperRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class WebsiteDeveloperServiceImpl
                       implements WebsiteDeveloperService{

    private final WebsiteDeveloperRepository developerRepository;
    private final PlatformOwnerRepository platformOwnerRepository;
    private final PasswordEncoder passwordEncoder;

    public WebsiteDeveloperServiceImpl(
            WebsiteDeveloperRepository developerRepository,
            PlatformOwnerRepository platformOwnerRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.developerRepository = developerRepository;
        this.platformOwnerRepository = platformOwnerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {

        String email = normalizeEmail(request.email());

        if (developerRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "A developer with this email already exists."
            );
        }

        if (!platformOwnerRepository.existsById(request.createdByOwnerId())) {
            throw new IllegalArgumentException(
                    "The specified platform owner does not exist."
            );
        }

        WebsiteDeveloper developer = new WebsiteDeveloper();

        developer.setName(request.name().trim());
        developer.setEmail(email);
        developer.setPassword(passwordEncoder.encode(request.password()));
        developer.setCreatedByOwnerId(request.createdByOwnerId());
        developer.setStatus(DeveloperStatus.PENDING);
        developer.setEmailVerified(false);

        WebsiteDeveloper saved = developerRepository.save(developer);

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {

        return developerRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {

        WebsiteDeveloper developer = findDeveloper(id);

        return mapToResponse(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDevelopersByStatus(
            DeveloperStatus status
    ) {

        return developerRepository.findAllByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDevelopersCreatedBy(Long platformOwnerId) {

        if (!platformOwnerRepository.existsById(platformOwnerId)) {
            throw new IllegalArgumentException(
                    "Platform owner not found."
            );
        }

        return developerRepository.findAllByCreatedByOwnerId(platformOwnerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public DeveloperResponse updateDeveloper(
            Long id,
            UpdateDeveloperRequest request
    ) {

        WebsiteDeveloper developer = findDeveloper(id);

        String email = normalizeEmail(request.email());

        developerRepository.findByEmail(email)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException(
                            "This email is already used by another developer."
                    );
                });

        developer.setName(request.name().trim());
        developer.setEmail(email);

        return mapToResponse(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponse updateDeveloperStatus(
            Long id,
            UpdateDeveloperStatusRequest request
    ) {

        WebsiteDeveloper developer = findDeveloper(id);

        developer.setStatus(request.status());

        return mapToResponse(developerRepository.save(developer));
    }

    @Override
    public void deactivateDeveloper(Long id) {

        WebsiteDeveloper developer = findDeveloper(id);

        developer.setStatus(DeveloperStatus.INACTIVE);

        developerRepository.save(developer);
    }

    private WebsiteDeveloper findDeveloper(Long id) {

        return developerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Website developer not found with ID: " + id
                ));
    }

    private DeveloperResponse mapToResponse(WebsiteDeveloper developer) {

        return new DeveloperResponse(
                developer.getId(),
                developer.getName(),
                developer.getEmail(),
                developer.getCreatedByOwnerId(),
                developer.getStatus(),
                developer.isEmailVerified(),
                developer.getCreatedAt(),
                developer.getUpdatedAt()
        );
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
