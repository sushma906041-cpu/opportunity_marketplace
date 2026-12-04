
package com.platform.ecom.auth.service;


import com.platform.ecom.auth.dto.*;
import com.platform.ecom.auth.entity.Role;
import com.platform.ecom.auth.entity.User;
import com.platform.ecom.auth.repository.UserRepository;

import com.platform.ecom.auth.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;


@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final EmailVerificationService emailVerificationService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            EmailVerificationService emailVerificationService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.emailVerificationService = emailVerificationService;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already registered");
        }

        Role role = parseMarketplaceRole(request.marketplaceRole());

        if (role != Role.BROKER
                && role != Role.GREEN_INVESTOR
                && role != Role.SELLER) {
            throw new IllegalArgumentException(
                    "Invalid marketplace role"
            );
        }

        User user = new User();

        user.setName(request.name().trim());
        user.setEmail(request.email().trim().toLowerCase(Locale.ROOT));
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(role);
        user.setEmailVerified(false);
        user.setEnabled(false);

        User savedUser = userRepository.save(user);

        // Send one verification method initially.
        emailVerificationService.sendVerificationLink(
                savedUser.getEmail()
        );

        emailVerificationService.sendVerificationOtp(savedUser.getEmail());

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                "Email verification pending"
        );
    }

    private Role parseMarketplaceRole(String value) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Marketplace role is required"
            );
        }

        String normalized = value.trim().toUpperCase(Locale.ROOT);

        // Temporary compatibility for the old frontend value.
        if (normalized.equals("GREEN_INVESTOR")) {
            normalized = "GREEN_INVESTOR";
        }

        try {
            return Role.valueOf(normalized);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Unsupported marketplace role"
            );
        }
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid email or password"
                        )
                );

        if (!user.isEnabled() || !user.isEmailVerified()) {
            throw new IllegalStateException(
                    "Please verify your email before logging in"
            );
        }

        String token = jwtService.generateToken(user.getEmail());

        return new AuthResponse(
                token,
                "Bearer",
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUserByEmail(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.isEmailVerified()
        );
    }


}
