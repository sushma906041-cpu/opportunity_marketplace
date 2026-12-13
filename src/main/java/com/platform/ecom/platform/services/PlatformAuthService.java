package com.platform.ecom.platform.services;

import com.platform.ecom.auth.security.JwtService;
import com.platform.ecom.platform.dto.PlatformOtpResponse;
import com.platform.ecom.platform.dto.auth.PlatformLoginRequest;
import com.platform.ecom.platform.dto.auth.PlatformMeResponse;
import com.platform.ecom.platform.dto.auth.PlatformRegisterRequest;
import com.platform.ecom.platform.entity.PlatformOwner;
import com.platform.ecom.platform.repository.PlatformOwnerRepository;
import com.platform.ecom.platformAuth.service.auth.PlatformEmailVerificationService;
import org.aspectj.weaver.patterns.IToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Locale;

@Service
public class PlatformAuthService {

    private final PlatformOwnerRepository platformOwnerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final PlatformEmailVerificationService emailVerificationService;

    public PlatformAuthService(
            PlatformOwnerRepository platformOwnerRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            PlatformEmailVerificationService emailVerificationService
    ) {
        this.platformOwnerRepository = platformOwnerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.emailVerificationService = emailVerificationService;
    }

    @Transactional
    public PlatformOtpResponse register(PlatformRegisterRequest request) {

        if (platformOwnerRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already registered");
        }





        PlatformOwner user = new PlatformOwner();

        user.setName(request.name().trim());
        user.setEmail(request.email().trim().toLowerCase(Locale.ROOT));
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setEnabled(false);


        PlatformOwner savedUser = platformOwnerRepository.save(user);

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

        PlatformOwner user = platformOwnerRepository
                .findByEmail(request.email())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid email or password"
                        )
                );

        if (!passwordEncoder.matches(
                request.password(),
                user.getPassword()
        )) {
            throw new IllegalArgumentException(
                    "Invalid email or password"
            );
        }


        if (!user.isEnabled() ) {
            throw new IllegalStateException(
                    "your account disabled"
            );
        }
        //Sending otp to login the owner
        System.out.println("Platform owner authenticated");
        emailVerificationService.sendVerificationOtp(user.getEmail());

        String token = jwtService.generateToken(user.getEmail() , "PLATFORM_OWNER");

        return new PlatformOtpResponse(
                "OTP sent to your mobile. It will expire in 10 minutes.",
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

        PlatformOwner user = platformOwnerRepository.findByEmail(email)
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
