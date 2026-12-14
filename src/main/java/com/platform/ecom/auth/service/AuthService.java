
package com.platform.ecom.auth.service;


import com.platform.ecom.auth.dto.*;
import com.platform.ecom.auth.dto.role.RoleResponse;
import com.platform.ecom.auth.entity.Role;
import com.platform.ecom.auth.entity.User;
import com.platform.ecom.auth.repository.UserRepository;

import com.platform.ecom.auth.repository.role.RoleRepository;
import com.platform.ecom.auth.security.JwtService;
import com.platform.ecom.website.website.entity.Website;
import com.platform.ecom.website.website.entity.WebsiteUser;
import com.platform.ecom.website.website.entity.WebsiteUserStatus;
import com.platform.ecom.website.website.repository.WebsiteRepository;
import com.platform.ecom.website.website.repository.WebsiteUserRepository;
import com.platform.ecom.website.website.service.WebsiteUserService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;


@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final EmailVerificationService emailVerificationService;
    private final WebsiteRepository websiteRepository;
    private final WebsiteUserRepository websiteUserRepository;
    private final WebsiteUserService websiteUserService;
    private final RoleRepository roleRepository;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            EmailVerificationService emailVerificationService,
            WebsiteRepository websiteRepository,
            WebsiteUserRepository websiteUserRepository,
            WebsiteUserService websiteUserService,
            RoleRepository roleRepository
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.emailVerificationService = emailVerificationService;
        this.websiteRepository = websiteRepository;
        this.websiteUserRepository = websiteUserRepository;
        this.websiteUserService = websiteUserService;
        this.roleRepository = roleRepository;
    }

    @Transactional
    public RegisterResponse register(
            RegisterRequest request,
            Long websiteId
    ) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        Website website = websiteRepository.findById(websiteId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Website not found")
                );

        if (request.roles() == null || request.roles().getId() == null) {
            throw new IllegalArgumentException("A valid website role is required");
        }

        // Never trust the submitted Role object itself.
        // Load the role from the current website.
        Role role = roleRepository.findByIdAndWebsiteId(
                        request.roles().getId(),
                        websiteId
                )
                .filter(Role::isEnabled)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid role for this website"
                        )
                );

        // Reuse the global user if the email already exists.
        User user = userRepository.findByEmail(email)
                .orElseGet(() -> {

                    User newUser = new User();

                    newUser.setName(request.name().trim());
                    newUser.setEmail(email);
                    newUser.setPassword(
                            passwordEncoder.encode(request.password())
                    );
                    newUser.addRole(role);
                    newUser.setEmailVerified(false);
                    newUser.setEnabled(false);

                    return userRepository.save(newUser);
                });

        // Assign this website's role without removing existing roles.
        // Assign this website's role without removing existing roles.
        user.addRole(role);
        userRepository.save(user);

        WebsiteUser membership =
                websiteUserService.createMembershipIfAbsent(website, user);

        if (membership.getStatus() == WebsiteUserStatus.SUSPENDED
                || membership.getStatus() == WebsiteUserStatus.REMOVED) {
            throw new IllegalStateException(
                    "This account cannot register on this website"
            );
        }

        if (membership.isEmailVerified()) {
            return new RegisterResponse(
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    "You are already registered on this website"
            );
        }

        // Both methods create separate website-specific credentials.
        emailVerificationService.sendVerificationLink(email, websiteId);
        emailVerificationService.sendVerificationOtp(email, websiteId);

        return new RegisterResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                "Email verification pending"
        );
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {

        String email = request.email().trim().toLowerCase(Locale.ROOT);

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.password()
                )
        );

        User user = userRepository.findByEmail(email)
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

        String token = jwtService.generateToken(
                user.getEmail(),
                "USER"
        );

        Set<RoleResponse> roleResponses = user.getRoles()
                .stream()
                .map(RoleResponse::from)
                .collect(Collectors.toSet());

        return new AuthResponse(
                token,
                "Bearer",
                user.getId(),
                user.getName(),
                user.getEmail(),
                roleResponses
        );
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUserByEmail(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        Set<RoleResponse> roleResponses = user.getRoles()
                .stream()
                .map(RoleResponse::from)
                .collect(Collectors.toSet());

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                roleResponses,
                user.isEmailVerified()
        );
    }


}
