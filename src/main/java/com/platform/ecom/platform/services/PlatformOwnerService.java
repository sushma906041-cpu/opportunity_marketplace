package com.platform.ecom.platform.services;

import com.platform.ecom.platform.dto.ChangePlatformOwnerPasswordRequest;
import com.platform.ecom.platform.dto.PlatformOwnerResponse;
import com.platform.ecom.platform.dto.UpdatePlatformOwnerRequest;
import com.platform.ecom.platform.entity.PlatformOwner;
import com.platform.ecom.platform.repository.PlatformOwnerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PlatformOwnerService {

    private final PlatformOwnerRepository ownerRepository;
    private final PasswordEncoder passwordEncoder;

    public PlatformOwnerService(
            PlatformOwnerRepository ownerRepository,
            PasswordEncoder passwordEncoder) {

        this.ownerRepository = ownerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public PlatformOwnerResponse getProfile(Long ownerId) {

        PlatformOwner owner = getOwner(ownerId);

        return mapToResponse(owner);
    }


    @Transactional(readOnly = true)
    public PlatformOwnerResponse getProfileByEmail(String email) {

        PlatformOwner owner = ownerRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Platform owner not found")
                );

        return mapToResponse(owner);
    }

    public PlatformOwnerResponse updateProfileByEmail(
            String email,
            UpdatePlatformOwnerRequest request) {

        PlatformOwner owner = ownerRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Platform owner not found")
                );

        owner.setName(request.name().trim());

        return mapToResponse(ownerRepository.save(owner));
    }

    public void changePasswordByEmail(
            String email,
            ChangePlatformOwnerPasswordRequest request) {

        PlatformOwner owner = ownerRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Platform owner not found")
                );

        if (!passwordEncoder.matches(
                request.currentPassword(), owner.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        if (passwordEncoder.matches(
                request.newPassword(), owner.getPassword())) {
            throw new IllegalArgumentException(
                    "New password must be different from current password"
            );
        }

        owner.setPassword(passwordEncoder.encode(request.newPassword()));
        ownerRepository.save(owner);
    }

    public PlatformOwnerResponse updateProfile(
            Long ownerId,
            UpdatePlatformOwnerRequest request) {

        PlatformOwner owner = getOwner(ownerId);

        owner.setName(request.name().trim());

        return mapToResponse(ownerRepository.save(owner));
    }

    public void changePassword(
            Long ownerId,
            ChangePlatformOwnerPasswordRequest request) {

        PlatformOwner owner = getOwner(ownerId);

        if (!passwordEncoder.matches(
                request.currentPassword(),
                owner.getPassword())) {

            throw new IllegalArgumentException(
                    "Current password is incorrect"
            );
        }

        if (passwordEncoder.matches(
                request.newPassword(),
                owner.getPassword())) {

            throw new IllegalArgumentException(
                    "New password must be different from current password"
            );
        }

        owner.setPassword(
                passwordEncoder.encode(request.newPassword())
        );

        ownerRepository.save(owner);
    }

    private PlatformOwner getOwner(Long ownerId) {

        return ownerRepository.findById(ownerId)
                .orElseThrow(() ->
                        new RuntimeException("Platform owner not found")
                );
    }

    private PlatformOwnerResponse mapToResponse(PlatformOwner owner) {

        return new PlatformOwnerResponse(
                owner.getId(),
                owner.getName(),
                owner.getEmail(),
                owner.isEnabled(),
                owner.getCreatedAt(),
                owner.getUpdatedAt()
        );
    }
}
