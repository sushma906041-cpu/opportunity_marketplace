package com.platform.ecom.auth.service.UserManagement;

import com.platform.ecom.auth.entity.User;
import com.platform.ecom.auth.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserManagementService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserManagementService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Create a new user
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setEnabled(true);
        user.setEmailVerified(false);

        User savedUser = userRepository.save(user);

        return mapToResponse(savedUser);
    }

    // Get all users
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get user by ID
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        return mapToResponse(user);
    }

    // Update permitted user details
    @Transactional
    public UserResponse updateUser(
            Long id,
            UpdateUserRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        user.setName(request.name());
        user.setPhone(request.phone());

        return mapToResponse(userRepository.save(user));
    }

    // Deactivate user instead of permanently deleting
    @Transactional
    public void deactivateUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        user.setEnabled(false);
        userRepository.save(user);
    }

    // Convert entity to safe response
    private UserResponse mapToResponse(User user) {

        List<String> roleNames = user.getRoles()
                .stream()
                .map(role -> role.getName())
                .toList();

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.isEnabled(),
                user.isEmailVerified(),
                roleNames,
                user.getCreatedAt()
        );
    }

    // Request and response DTOs
    public record CreateUserRequest(
            String name,
            String email,
            String phone,
            String password
    ) {}

    public record UpdateUserRequest(
            String name,
            String phone
    ) {}

    public record UserResponse(
            Long id,
            String name,
            String email,
            String phone,
            boolean enabled,
            boolean emailVerified,
            List<String> roles,
            LocalDateTime createdAt
    ) {}
}
