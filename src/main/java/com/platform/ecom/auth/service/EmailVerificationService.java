package main.java.com.platform.ecom.auth.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import main.java.com.platform.ecom.auth.dto.AuthResponse;
import main.java.com.platform.ecom.auth.dto.otp.APIOtpVerificationCode;
import main.java.com.platform.ecom.auth.dto.otp.EmailForOtp;
import main.java.com.platform.ecom.auth.entity.User;
import main.java.com.platform.ecom.auth.entity.VerificationToken;
import main.java.com.platform.ecom.auth.repository.UserRepository;
import main.java.com.platform.ecom.auth.repository.VerificationTokenRepository;
import main.java.com.platform.ecom.auth.security.JwtService;
import main.java.com.platform.ecom.auth.security.TokenUtils;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;


@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private static final Random SECURE_RANDOM = new SecureRandom();
    private final UserRepository userRepository;
    private final VerificationTokenRepository tokenRepository;
    private final EmailService emailService;
    private final JwtService jwtService;

    private static final long TOKEN_EXPIRY_Minute = 10;


   //For new registration
    @Transactional
    public void sendVerificationLink(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        if (user.isEmailVerified() || user.isEnabled()) {
            throw new IllegalStateException("User is already verified");
        }

        createVerificationToken(user);
    }

    //checking for
    @Transactional
    public void sendVerificationOtp(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        if (user.isEmailVerified() || user.isEnabled()) {
            throw new IllegalStateException("User is already verified");
        }

        createOTPRequest(user);

    }



    //Create and send verification link
    @Transactional
    public void createVerificationToken(User user) {

        System.out.println("Now verifcationtoken will generated of r user " + user.getEmail());

        tokenRepository.deleteByUser(user);

        String rawToken = TokenUtils.generateToken();

        VerificationToken verificationToken = new VerificationToken();

        verificationToken.setUser(user);
        verificationToken.setTokenHash(
                TokenUtils.hashToken(rawToken)
        );
        verificationToken.setExpiresAt(
                LocalDateTime.now().plusMinutes(TOKEN_EXPIRY_Minute)
        );

        tokenRepository.save(verificationToken);

        //checking mail verification
        emailService.checkMailConfiguration();

        emailService.sendVerificationEmail(
                user.getEmail(),
                rawToken
        );
    }

    //create and send otp
    @Transactional
    public void createOTPRequest(User user) {

        System.out.println("Now otp will generated of r user " + user);

        // Remove previous verification credentials
        tokenRepository.deleteByUser(user);

        // Generate six-digit OTP
        String otp = String.format(
                "%06d",
                SECURE_RANDOM.nextInt(1_000_000)
        );

        VerificationToken verificationToken = new VerificationToken();

        verificationToken.setUser(user);
        verificationToken.setOtpHash(
                TokenUtils.hashToken(otp)
        );
        verificationToken.setExpiresAt(
                LocalDateTime.now().plusMinutes(TOKEN_EXPIRY_Minute)
        );

        tokenRepository.save(verificationToken);

        emailService.sendVerificationOTPToEmail(
                user.getEmail(),
                otp
        );


    }

    //verify using email link
    @Transactional
    public void verifyEmail(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException("Invalid verification token");
        }

        String tokenHash = TokenUtils.hashToken(rawToken);

        VerificationToken verificationToken =
                tokenRepository.findByTokenHash(tokenHash)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid verification token"
                                )
                        );

        if (verificationToken.getUsedAt() != null) {
            throw new IllegalArgumentException(
                    "Verification token has already been used"
            );
        }

        if (verificationToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Verification token has expired"
            );
        }

        User user = verificationToken.getUser();

        user.setEmailVerified(true);
        user.setEnabled(true);

        verificationToken.setUsedAt(LocalDateTime.now());

        userRepository.save(user);
        tokenRepository.save(verificationToken);


    }

    //Verify email using otp
    public AuthResponse verifyEmailUsingOtp(APIOtpVerificationCode otpCode) {

        if (otpCode == null
                || otpCode.email() == null
                || otpCode.email().isBlank()
                || otpCode.otp() == null
                || otpCode.otp().isBlank()) {

            throw new IllegalArgumentException(
                    "Invalid verification details"
            );
        }

        String otpHash = TokenUtils.hashToken(otpCode.otp());

        VerificationToken verificationToken =
                tokenRepository.findByOtpHashAndUser_Email(
                                otpHash,
                                otpCode.email()
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid verification code"
                                )
                        );


        if (verificationToken.getUsedAt() != null) {
            throw new IllegalArgumentException(
                    "Verification code has already been used"
            );
        }

        if (verificationToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Verification code has expired"
            );
        }

        User user = verificationToken.getUser();

        user.setEmailVerified(true);
        user.setEnabled(true);

        verificationToken.setUsedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);
        tokenRepository.save(verificationToken);

        //return user credntila
        String token = jwtService.generateToken(user.getEmail());

        return new AuthResponse(
                token,
                "Bearer",
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole()
        );

    }

    @Transactional
    public void resendVerificationEmail(String email) {

      Optional<User> user = userRepository.findByEmail(email);

       sendVerificationLink(email);



    }

    @Transactional
    public void resendVerificationOtpEmail(String email) {

        System.out.println("Request is seding for otp for " + email);

        userRepository.findByEmail(email);


         sendVerificationOtp(email);


    }




}
