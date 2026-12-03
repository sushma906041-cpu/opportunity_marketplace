
package main.java.com.platform.ecom.auth.service;


import main.java.com.platform.ecom.auth.dto.*;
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

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CustomDetailsService customDetailsService;
    private final AuthenticationManager authenticationManager;
    private final EmailVerificationService emailVerificationService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            CustomDetailsService customDetailsService, AuthenticationManager authenticationManager, EmailVerificationService emailVerificationService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.customDetailsService = customDetailsService;
        this.authenticationManager = authenticationManager;
        this.emailVerificationService = emailVerificationService;
    }

    public RegisterResponse register(RegisterRequest request) {

        Optional<User> existingUser =
                userRepository.findByEmail(request.getEmail());

        if (existingUser.isPresent()) {

            User user = existingUser.get();

            if (user.isEmailVerified() && user.isEnabled()) {
                throw new RuntimeException("Email already registered");
            }

        }

        // No existing user: continue with normal registration.

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        user.setRole(Role.CUSTOMER);
        user.setEmailVerified(false);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setEnabled(false);

        User savedUser = userRepository.save(user);
        //Now verify the identity
        emailVerificationService.sendVerificationLink(savedUser.getEmail());

        //also sending otp request
        emailVerificationService.sendVerificationOtp(savedUser.getEmail());


       return  new RegisterResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
               "Email" +
                       " Verification pending"
        );
    }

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

    public UserResponse getCurrentUserByEmail(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );



        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }

    //...............................Admin..........................

    public AuthResponse registerAdmin(RegisterRequest request) {

        // Check whether email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        LocalDateTime now = LocalDateTime.now();

        User admin = new User();

        admin.setName(request.getName());
        admin.setEmail(request.getEmail());

        // Always encode the password
        admin.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        // Assign ADMIN role
        admin.setRole(Role.STORE_ADMIN);

        admin.setCreatedAt(now);
        admin.setUpdatedAt(now);
        admin.setEnabled(true);

        // Save admin
        User savedAdmin = userRepository.save(admin);

        // Generate JWT
        String token = jwtService.generateToken(savedAdmin.getEmail());

        return new AuthResponse(
                token,
                "Bearer",
                savedAdmin.getId(),
                savedAdmin.getName(),
                savedAdmin.getEmail(),
                savedAdmin.getRole()
        );
    }



}
