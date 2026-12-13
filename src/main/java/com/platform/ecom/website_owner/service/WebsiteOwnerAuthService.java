package com.platform.ecom.website_owner.service;

import com.platform.ecom.auth.security.JwtService;
import com.platform.ecom.platform.dto.PlatformOtpResponse;
import com.platform.ecom.platform.dto.auth.PlatformLoginRequest;
import com.platform.ecom.platform.dto.auth.PlatformMeResponse;
import com.platform.ecom.platform.dto.auth.PlatformRegisterRequest;
import com.platform.ecom.platformAuth.service.websiteOwner.WebsiteOwnerEmailVerificationService;
import com.platform.ecom.website_owner.entity.WebsiteOwner;
import com.platform.ecom.website_owner.repository.WebsiteOwnerRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Locale;

@Service
public class WebsiteOwnerAuthService {

    private final WebsiteOwnerRepository websiteOwnerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final WebsiteOwnerEmailVerificationService emailVerificationService;

    public WebsiteOwnerAuthService(
            WebsiteOwnerRepository websiteOwnerRepository, PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            WebsiteOwnerEmailVerificationService emailVerificationService

    ) {
        this.websiteOwnerRepository = websiteOwnerRepository;
        this.emailVerificationService = emailVerificationService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;


    }

    @Transactional
    public PlatformOtpResponse register(PlatformRegisterRequest request) {

        if (websiteOwnerRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already registered");
        }





        WebsiteOwner user = new WebsiteOwner();

        user.setName(request.name().trim());
        user.setEmail(request.email().trim().toLowerCase(Locale.ROOT));
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setEnabled(false);
        user.setEmailVerified(false);


        WebsiteOwner savedUser = websiteOwnerRepository.save(user);

        // Send one verification method to devloper
        emailVerificationService.sendVerificationLink(
                savedUser.getEmail()
        );

        emailVerificationService.sendVerificationOtp(user.getEmail());

        return new PlatformOtpResponse(
                "OTP sent to owner mobile. It will expire in 10 minutes.",
                savedUser.getEmail(),
                LocalDateTime.now()
                        .plusMinutes(10)
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli(),
                "please verify your email");
    }


    @Transactional
    public PlatformOtpResponse login(PlatformLoginRequest request) {

        String email = request.email().trim().toLowerCase(Locale.ROOT);

        WebsiteOwner user = websiteOwnerRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        if (!user.isEnabled()) {
            throw new IllegalStateException("Your account is disabled");
        }

        if (!user.isEmailVerified()) {
            throw new IllegalStateException("Please verify your email first");
        }

        // Send OTP to registered email
        emailVerificationService.sendVerificationOtp(user.getEmail());

        // Generate account-specific JWT
        String token = jwtService.generateToken(
                user.getEmail(),
                "WEBSITE_OWNER"
        );

        return new PlatformOtpResponse(
                "OTP sent to your registered email. It will expire in 10 minutes.",
                user.getEmail(),
                LocalDateTime.now()
                        .plusMinutes(10)
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli(),
                token
        );
    }






    @Transactional(readOnly = true)
    public PlatformMeResponse getCurrentUserByEmail(String email) {

         WebsiteOwner user = websiteOwnerRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        return new PlatformMeResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.isEnabled(),
                user.getCreatedAt()
        );
    }




}
