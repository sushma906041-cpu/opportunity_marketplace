package com.platform.ecom.auth.service;

import com.platform.ecom.auth.dto.role.RoleResponse;
import com.platform.ecom.website.website.entity.WebsiteUser;
import com.platform.ecom.website.website.repository.WebsiteUserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import com.platform.ecom.auth.dto.AuthResponse;
import com.platform.ecom.auth.dto.otp.APIOtpVerificationCode;
import com.platform.ecom.auth.dto.otp.EmailForOtp;
import com.platform.ecom.auth.entity.User;
import com.platform.ecom.auth.entity.VerificationToken;
import com.platform.ecom.auth.repository.UserRepository;
import com.platform.ecom.auth.repository.VerificationTokenRepository;
import com.platform.ecom.auth.security.JwtService;
import com.platform.ecom.auth.security.TokenUtils;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private static final Random SECURE_RANDOM = new SecureRandom();
    private final UserRepository userRepository;
    private final VerificationTokenRepository tokenRepository;
    private final EmailService emailService;
    private final JwtService jwtService;
    private final WebsiteUserRepository websiteUserRepository;

    private static final long TOKEN_EXPIRY_MINUTES = 10;


    // ---------------- SEND VERIFICATION LINK ----------------

    @Transactional
    public void sendVerificationLink(String email, Long websiteId) {

        WebsiteUser membership = getMembership(email, websiteId);

        if (membership.isEmailVerified()) {
            throw new IllegalStateException(
                    "Membership email is already verified"
            );
        }

        createVerificationToken(membership);
    }

    // ---------------- SEND VERIFICATION OTP ----------------

    @Transactional
    public void sendVerificationOtp(String email, Long websiteId) {

        WebsiteUser membership = getMembership(email, websiteId);

        if (membership.isEmailVerified()) {
            throw new IllegalStateException(
                    "Membership email is already verified"
            );
        }

        createOTPRequest(membership);
    }

    // ---------------- CREATE LINK TOKEN ----------------

    @Transactional
    public void createVerificationToken(WebsiteUser membership) {

        tokenRepository.deleteByWebsiteUserAndTokenHashIsNotNull(
                membership
        );

        String rawToken = TokenUtils.generateToken();

        VerificationToken verificationToken = new VerificationToken();

        verificationToken.setUser(membership.getUser());
        verificationToken.setWebsiteUser(membership);
        verificationToken.setTokenHash(
                TokenUtils.hashToken(rawToken)
        );
        verificationToken.setExpiresAt(
                LocalDateTime.now().plusMinutes(TOKEN_EXPIRY_MINUTES)
        );

        tokenRepository.save(verificationToken);

        emailService.sendVerificationEmail(
                membership.getUser().getEmail(),
                rawToken
        );
    }

    // ---------------- CREATE OTP ----------------

    @Transactional
    public void createOTPRequest(WebsiteUser membership) {

        tokenRepository.deleteByWebsiteUserAndOtpHashIsNotNull(
                membership
        );

        String otp = String.format(
                "%06d",
                SECURE_RANDOM.nextInt(1_000_000)
        );

        VerificationToken verificationToken = new VerificationToken();

        verificationToken.setUser(membership.getUser());
        verificationToken.setWebsiteUser(membership);
        verificationToken.setOtpHash(
                TokenUtils.hashToken(otp)
        );
        verificationToken.setExpiresAt(
                LocalDateTime.now().plusMinutes(TOKEN_EXPIRY_MINUTES)
        );

        tokenRepository.save(verificationToken);

        emailService.sendVerificationOTPToEmail(
                membership.getUser().getEmail(),
                otp
        );
    }

    // ---------------- VERIFY EMAIL LINK ----------------

    @Transactional
    public void verifyEmail(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid verification token"
            );
        }

        String tokenHash = TokenUtils.hashToken(rawToken);

        VerificationToken verificationToken =
                tokenRepository.findByTokenHash(tokenHash)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid verification token"
                                )
                        );

        validateToken(verificationToken);

        WebsiteUser membership = verificationToken.getWebsiteUser();

        if (membership == null) {
            throw new IllegalArgumentException(
                    "This is not a website registration token"
            );
        }

        markVerified(verificationToken, membership);
    }

    // ---------------- VERIFY OTP ----------------

    @Transactional
    public AuthResponse verifyEmailUsingOtp(
            APIOtpVerificationCode otpCode,
            Long websiteId
    ) {

        if (otpCode == null
                || otpCode.email() == null
                || otpCode.email().isBlank()
                || otpCode.otp() == null
                || otpCode.otp().isBlank()) {

            throw new IllegalArgumentException(
                    "Invalid verification details"
            );
        }

        String email = otpCode.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        String otpHash = TokenUtils.hashToken(otpCode.otp());

        VerificationToken verificationToken =
                tokenRepository
                        .findByOtpHashAndUser_EmailAndWebsiteUser_Website_Id(
                                otpHash,
                                email,
                                websiteId
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid verification code"
                                )
                        );

        validateToken(verificationToken);

        WebsiteUser membership = verificationToken.getWebsiteUser();

        if (membership == null) {
            throw new IllegalArgumentException(
                    "This is not a website registration OTP"
            );
        }

        User savedUser = markVerified(
                verificationToken,
                membership
        );

        String token = jwtService.generateToken(
                savedUser.getEmail(),
                "USER"
        );

        Set<RoleResponse> roleResponses = savedUser.getRoles()
                .stream()
                .map(RoleResponse::from)
                .collect(Collectors.toSet());

        return new AuthResponse(
                token,
                "Bearer",
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                roleResponses
        );
    }

    // ---------------- RESEND EMAIL ----------------

    @Transactional
    public void resendVerificationEmail(
            String email,
            Long websiteId
    ) {
        sendVerificationLink(email, websiteId);
    }

    // ---------------- RESEND OTP ----------------

    @Transactional
    public void resendVerificationOtpEmail(
            String email,
            Long websiteId
    ) {
        sendVerificationOtp(email, websiteId);
    }

    // ---------------- PRIVATE HELPERS ----------------

    private WebsiteUser getMembership(
            String email,
            Long websiteId
    ) {

        String normalizedEmail = email.trim()
                .toLowerCase(Locale.ROOT);

        return websiteUserRepository
                .findByWebsite_IdAndUser_Email(
                        websiteId,
                        normalizedEmail
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Website membership not found"
                        )
                );
    }

    private void validateToken(VerificationToken verificationToken) {

        if (verificationToken.getUsedAt() != null) {
            throw new IllegalArgumentException(
                    "Verification credential has already been used"
            );
        }

        if (verificationToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Verification credential has expired"
            );
        }
    }

    private User markVerified(
            VerificationToken verificationToken,
            WebsiteUser membership
    ) {

        User user = membership.getUser();

        user.setEmailVerified(true);
        user.setEnabled(true);

        membership.setEmailVerified(true);

        verificationToken.setUsedAt(LocalDateTime.now());

        userRepository.save(user);
        tokenRepository.save(verificationToken);

        return user;
    }


}
