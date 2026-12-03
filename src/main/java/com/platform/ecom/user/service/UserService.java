package main.java.com.platform.ecom.user.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import main.java.com.platform.ecom.auth.entity.User;
import main.java.com.platform.ecom.auth.repository.UserRepository;
import main.java.com.platform.ecom.user.dto.UserProfileResponseDto;
import main.java.com.platform.ecom.user.dto.UserProfileUpdateRequestDto;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;

    // GET CURRENT LOGGED-IN USER PROFILE
    @Transactional(readOnly = true)
    public UserProfileResponseDto getMyProfile() {

        User user = getCurrentUser();

        return mapToResponse(user);
    }

    // UPDATE CURRENT LOGGED-IN USER PROFILE
    public UserProfileResponseDto updateMyProfile(
            UserProfileUpdateRequestDto request
    ) {

        User user = getCurrentUser();

        // Combine first name and last name
        String fullName = request.firstName().trim()
                + " "
                + request.lastName().trim();

        user.setName(fullName);

        // Update phone
        user.setPhone(
                request.phone() == null || request.phone().isBlank()
                        ? null
                        : request.phone().trim()
        );

        User updatedUser = userRepository.save(user);

        return mapToResponse(updatedUser);
    }

    // GET CURRENT USER FROM SECURITY CONTEXT
    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getPrincipal().equals("anonymousUser")) {

            throw new IllegalStateException(
                    "User is not authenticated"
            );
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Authenticated user not found"
                        )
                );
    }

    // ENTITY TO RESPONSE DTO
    private UserProfileResponseDto mapToResponse(User user) {

        String fullName = user.getName() == null
                ? ""
                : user.getName().trim();

        String firstName = "";
        String lastName = "";

        int spaceIndex = fullName.indexOf(" ");

        if (spaceIndex >= 0) {
            firstName = fullName.substring(0, spaceIndex);
            lastName = fullName.substring(spaceIndex + 1).trim();
        } else {
            firstName = fullName;
        }

        return new UserProfileResponseDto(
                user.getId(),
                firstName,
                lastName,
                user.getEmail(),
                user.getPhone(),
                user.getRole().name(),
                user.getStore() != null
                        ? user.getStore().getId()
                        : null,
                user.isEnabled(),
                user.isEmailVerified()
        );
    }
}
