package com.platform.ecom.platformAuth.service.websiteOwner;

import com.platform.ecom.auth.security.JwtService;
import com.platform.ecom.auth.security.TokenUtils;
import com.platform.ecom.platform.entity.PlatformOwner;
import com.platform.ecom.platformAuth.dto.APIOPTOwnerVerificationCode;
import com.platform.ecom.platformAuth.dto.OwnerAuthResponse;
import com.platform.ecom.platformAuth.entity.AccountTypeVerificationToken;
import com.platform.ecom.platformAuth.entity.OwnerVerificationToken;
import com.platform.ecom.platformAuth.entity.VerificationPurpose;
import com.platform.ecom.platformAuth.repository.OwnerVerificationTokenRepository;
import com.platform.ecom.platformAuth.service.auth.PlatformEmailService;
import com.platform.ecom.website_developer.entity.WebsiteDeveloper;
import com.platform.ecom.website_developer.repository.WebsiteDeveloperRepository;
import com.platform.ecom.website_owner.entity.WebsiteOwner;
import com.platform.ecom.website_owner.repository.WebsiteOwnerRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Random;

@Service
public class WebsiteOwnerEmailVerificationService {

    private static final Random SECURE_RANDOM = new SecureRandom();
    private final WebsiteOwnerRepository websiteOwnerRepository;
    private final OwnerVerificationTokenRepository tokenRepository;
    private final PlatformEmailService emailService;
    private final JwtService jwtService;

    private static final long TOKEN_EXPIRY_Minute = 10;

    public WebsiteOwnerEmailVerificationService(WebsiteOwnerRepository websiteOwnerRepository, OwnerVerificationTokenRepository tokenRepository, PlatformEmailService emailService, JwtService jwtService) {
        this.websiteOwnerRepository = websiteOwnerRepository;


        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
        this.jwtService = jwtService;
    }


    //For new registration
    @Transactional
    public void sendVerificationLink(String email) {

        WebsiteOwner user = websiteOwnerRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );


        createVerificationToken(user);
    }

    //checking for
    @Transactional
    public void sendVerificationOtp(String email) {

        WebsiteOwner user = websiteOwnerRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );


        createOTPRequest(user);

    }

    //Create and send verification link
    @Transactional
    public void createVerificationToken(WebsiteOwner user) {

        System.out.println("Now verifcationtoken will generated of r user " + user.getEmail());

        tokenRepository.deleteByAccountTypeAndAccountIdAndPurpose(
                AccountTypeVerificationToken.WEBSITE_OWNER,
                user.getId(),
                VerificationPurpose.EMAIL_VERIFICATION
        );

        String rawToken = TokenUtils.generateToken();

        OwnerVerificationToken verificationToken = new OwnerVerificationToken();


        verificationToken.setAccountType(AccountTypeVerificationToken.WEBSITE_OWNER);

        verificationToken.setAccountId(user.getId());

        verificationToken.setPurpose(
                VerificationPurpose.EMAIL_VERIFICATION
        );
        verificationToken.setTokenHash(
                TokenUtils.hashToken(rawToken)
        );
        verificationToken.setExpiresAt(
                LocalDateTime.now().plusMinutes(TOKEN_EXPIRY_Minute)
        );



        tokenRepository.save(verificationToken);


        emailService.sendVerificationEmail(
                user.getEmail(),
                rawToken
        );
    }

    //create and send otp
    @Transactional
    public void createOTPRequest(WebsiteOwner user) {

        System.out.println("Now otp will generated of r user " + user);

        // Remove previous verification credentials
        tokenRepository.deleteByAccountTypeAndAccountIdAndPurpose(
                AccountTypeVerificationToken.WEBSITE_OWNER,
                user.getId(),
                VerificationPurpose.EMAIL_VERIFICATION
        );

        // Generate six-digit OTP
        String otp = String.format(
                "%06d",
                SECURE_RANDOM.nextInt(1_000_000)
        );
        OwnerVerificationToken verificationToken = new OwnerVerificationToken();


        verificationToken.setAccountType(AccountTypeVerificationToken.WEBSITE_OWNER);

        verificationToken.setAccountId(user.getId());

        verificationToken.setPurpose(
                VerificationPurpose.EMAIL_VERIFICATION
        );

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

        OwnerVerificationToken verificationToken =
                tokenRepository.findByTokenHashAndAccountType(
                        tokenHash,
                        AccountTypeVerificationToken.WEBSITE_OWNER
                ).orElseThrow(() ->
                        new IllegalArgumentException("Invalid verification token")
                );

        if (verificationToken.getPurpose()
                != VerificationPurpose.EMAIL_VERIFICATION) {
            throw new IllegalArgumentException("Invalid verification purpose");
        }

        if (verificationToken.getUsedAt() != null) {
            throw new IllegalArgumentException(
                    "Verification token has already been used"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        if (verificationToken.getExpiresAt().isBefore(now)) {
            throw new IllegalArgumentException(
                    "Verification token has expired"
            );
        }

        WebsiteOwner user = websiteOwnerRepository
                .findById(verificationToken.getAccountId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Website owner not found")
                );

        // Mark email as verified
        user.setEmailVerified(true);

        websiteOwnerRepository.save(user);

        // Mark token as used
        verificationToken.setUsedAt(now);

        tokenRepository.save(verificationToken);
    }

    //Verify email using otp
    @Transactional
    public OwnerAuthResponse verifyEmailUsingOtp(
            APIOPTOwnerVerificationCode otpCode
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
                .toLowerCase(java.util.Locale.ROOT);

        WebsiteOwner user = websiteOwnerRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        String otpHash = TokenUtils.hashToken(otpCode.otp());

        OwnerVerificationToken verificationToken =
                tokenRepository.findByOtpHashAndAccountTypeAndAccountId(
                        otpHash,
                        AccountTypeVerificationToken.WEBSITE_OWNER,
                        user.getId()
                ).orElseThrow(() ->
                        new IllegalArgumentException("Invalid verification code")
                );

        if (verificationToken.getPurpose()
                != VerificationPurpose.EMAIL_VERIFICATION) {
            throw new IllegalArgumentException("Invalid verification purpose");
        }

        if (verificationToken.getUsedAt() != null) {
            throw new IllegalArgumentException(
                    "Verification code has already been used"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        if (verificationToken.getExpiresAt().isBefore(now)) {
            throw new IllegalArgumentException(
                    "Verification code has expired"
            );
        }

        // Verify website owner's email
        user.setEmailVerified(true);

        websiteOwnerRepository.save(user);

        // Consume OTP
        verificationToken.setUsedAt(now);

        tokenRepository.save(verificationToken);

        // Generate JWT after successful verification
        String token = jwtService.generateToken(
                user.getEmail(),
                "WEBSITE_OWNER"
        );

        return new OwnerAuthResponse(
                token,
                "Bearer",
                user.getId(),
                user.getName(),
                user.getEmail(),
                "WEBSITE OWNER"
        );
    }
}
