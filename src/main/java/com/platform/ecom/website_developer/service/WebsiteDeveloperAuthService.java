package com.platform.ecom.website_developer.service;

import com.platform.ecom.auth.security.JwtService;
import com.platform.ecom.platform.dto.PlatformOtpResponse;
import com.platform.ecom.platform.dto.auth.PlatformLoginRequest;
import com.platform.ecom.platform.dto.auth.PlatformMeResponse;
import com.platform.ecom.platform.dto.auth.PlatformRegisterRequest;
import com.platform.ecom.platform.entity.PlatformOwner;
import com.platform.ecom.platform.repository.PlatformOwnerRepository;
import com.platform.ecom.platformAuth.service.auth.PlatformEmailVerificationService;
import com.platform.ecom.platformAuth.service.developer.DeveloperEmailVerificationService;
import com.platform.ecom.website_developer.entity.DeveloperStatus;
import com.platform.ecom.website_developer.entity.WebsiteDeveloper;
import com.platform.ecom.website_developer.repository.WebsiteDeveloperRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Locale;

@Service
public class WebsiteDeveloperAuthService {

    private final WebsiteDeveloperRepository websiteDeveloperRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final DeveloperEmailVerificationService emailVerificationService;

    public WebsiteDeveloperAuthService(

            WebsiteDeveloperRepository websiteDeveloperRepository, PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            DeveloperEmailVerificationService emailVerificationService
            ) {
        this.websiteDeveloperRepository = websiteDeveloperRepository;

        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;

        this.emailVerificationService = emailVerificationService;
    }

    @Transactional
    public PlatformOtpResponse register(PlatformRegisterRequest request) {

        if (websiteDeveloperRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already registered");
        }





        WebsiteDeveloper user = new WebsiteDeveloper();

        user.setName(request.name().trim());
        user.setEmail(request.email().trim().toLowerCase(Locale.ROOT));
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setEmailVerified(false);
        // Self-registration: no PlatformOwner creator.
        user.setCreatedByOwnerId(null);

        WebsiteDeveloper savedUser = websiteDeveloperRepository.save(user);

        // Send one verification method to owner.
        emailVerificationService.sendVerificationLink(
                savedUser.getEmail()
        );

        emailVerificationService.sendVerificationOtp(savedUser.getEmail());

        return new PlatformOtpResponse(
                "OTP sent to owner mobile. It will expire in 10 minutes.",
                savedUser.getEmail(),
                LocalDateTime.now()
                        .plusMinutes(10)
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli(),
                "token will generated after registration");
    }



    @Transactional
    public PlatformOtpResponse login(
            PlatformLoginRequest request) {



        WebsiteDeveloper user = websiteDeveloperRepository
                .findByEmail(request.email().trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        if (!user.isEmailVerified()) {
            throw new IllegalStateException("Please verify your email first");
        }

        if (user.getStatus() != DeveloperStatus.ACTIVE) {
            throw new IllegalStateException("Your developer account is not active");
        }

        String token = jwtService.generateToken(
                user.getEmail(),
                "WEBSITE_DEVELOPER"
        );

        return new PlatformOtpResponse(
                "Susecssuflull login",
                user.getEmail(),
                LocalDateTime.now()
                        .plusMinutes(10)
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli(),
                token);
    }

    @Transactional(readOnly = true)
    public PlatformMeResponse getCurrentUserByEmail(String email) {


        WebsiteDeveloper user = websiteDeveloperRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        return new PlatformMeResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                true,
                user.getCreatedAt()
        );


    }

}
