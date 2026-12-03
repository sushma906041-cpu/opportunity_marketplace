package main.java.com.platform.ecom.auth.service;


import main.java.com.platform.ecom.auth.dto.AuthResponse;
import main.java.com.platform.ecom.auth.dto.LoginRequest;
import main.java.com.platform.ecom.auth.dto.RegisterRequest;
import main.java.com.platform.ecom.auth.dto.UserResponse;
import main.java.com.platform.ecom.auth.entity.Role;
import main.java.com.platform.ecom.auth.entity.User;
import main.java.com.platform.ecom.auth.repository.UserRepository;
import main.java.com.platform.ecom.auth.security.JwtService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class StoreAdminAuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CustomDetailsService customDetailsService;
    private final AuthenticationManager authenticationManager;
    private final EmailVerificationService emailVerificationService;


    public StoreAdminAuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService, CustomDetailsService customDetailsService, AuthenticationManager authenticationManager, EmailVerificationService emailVerificationService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.customDetailsService = customDetailsService;
        this.authenticationManager = authenticationManager;
        this.emailVerificationService = emailVerificationService;
    }

    //-----------------------Platform_adminpart-----------------------



    //..............Creation of store adimn by platfrom admin ............

    // Reusable platform admin verification
    private User verifyPlatformAdmin(UserDetails userDetails) {

        System.out.println("STEP 3: Looking for paltform admin: " + userDetails.getUsername());
        User admin = userRepository.findByEmail(
                userDetails.getUsername()
        ).orElseThrow(() ->
                new UsernameNotFoundException("User not found")
        );

        if (!admin.isEnabled() ||
                admin.getRole() != Role.PLATFORM_ADMIN) {

            throw new AccessDeniedException(
                    "Only platform admins can creaet store admin account"
            );
        }

        return admin;
    }


    //1. Register new platform admin by existing admin
    @Transactional
    public UserResponse registerAdmin(RegisterRequest request, UserDetails userDetails) {
        verifyPlatformAdmin(userDetails);

        System.out.println("Platform admin verifie... ");

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        user.setRole(Role.PLATFORM_ADMIN);
        user.setEmailVerified(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setEnabled(true);

        User savedUser = userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail()
        );
    }

    //login request for platform admin
    @Transactional
    public AuthResponse loginAdmin(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password")
                );

        if (!user.isEnabled()) {
            throw new RuntimeException("Account is disabled");
        }

        if (user.getRole() != Role.PLATFORM_ADMIN) {
            throw new RuntimeException("Only platform admin can logic , you are not store admin");
        }

        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        );

        if (!passwordMatches) {
            throw new RuntimeException("Invalid email or password");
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



    @Transactional
    public UserResponse registerStoreAdmin(RegisterRequest request, UserDetails userDetails) {
        verifyPlatformAdmin(userDetails);

        System.out.println("Platform admin verifie... ");

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        user.setRole(Role.STORE_ADMIN);
        user.setEmailVerified(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setEnabled(true);

        User savedUser = userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail()
        );
    }

    //------------------------------Store-Admin-----------------------------

    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password")
                );

        if (!user.isEnabled()) {
            throw new RuntimeException("Account is disabled");
        }

        if (user.getRole() != Role.STORE_ADMIN) {
            throw new RuntimeException("Only store admin can logic , you are not store admin");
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


    public UserResponse getCurrentUserByEmail(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        if (user.getRole() != Role.STORE_ADMIN) {
            throw new RuntimeException("Only store admin can login , you are not store admin");
        }

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }


}
