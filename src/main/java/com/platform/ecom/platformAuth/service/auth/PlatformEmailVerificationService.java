package com.platform.ecom.platformAuth.service.auth;


import com.platform.ecom.auth.dto.otp.APIOtpVerificationCode;
import com.platform.ecom.auth.security.JwtService;
import com.platform.ecom.auth.security.TokenUtils;
import com.platform.ecom.platform.entity.PlatformOwner;
import com.platform.ecom.platform.repository.PlatformOwnerRepository;
import com.platform.ecom.platformAuth.dto.APIOPTOwnerVerificationCode;
import com.platform.ecom.platformAuth.dto.OwnerAuthResponse;
import com.platform.ecom.platformAuth.entity.AccountTypeVerificationToken;
import com.platform.ecom.platformAuth.entity.OwnerVerificationToken;
import com.platform.ecom.platformAuth.entity.VerificationPurpose;
import com.platform.ecom.platformAuth.repository.OwnerVerificationTokenRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Random;

@Service
public class PlatformEmailVerificationService {

    private static final Random SECURE_RANDOM = new SecureRandom();
    private final PlatformOwnerRepository platformOwnerRepository;
    private final OwnerVerificationTokenRepository tokenRepository;
    private final PlatformEmailService emailService;
    private final JwtService jwtService;

    private static final long TOKEN_EXPIRY_Minute = 10;

    public PlatformEmailVerificationService(PlatformOwnerRepository platformOwnerRepository, OwnerVerificationTokenRepository tokenRepository, PlatformEmailService emailService, JwtService jwtService) {
        this.platformOwnerRepository = platformOwnerRepository;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
        this.jwtService = jwtService;
    }


    //For new registration
    @Transactional
    public void sendVerificationLink(String email) {

        PlatformOwner user = platformOwnerRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );



        createVerificationToken(user);
    }

    //checking for
    @Transactional
    public void sendVerificationOtp(String email) {

        PlatformOwner user = platformOwnerRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );




        createOTPRequest(user);

    }



    //Create and send verification link
    @Transactional
    public void createVerificationToken(PlatformOwner user) {

        System.out.println("Now verifcationtoken will generated of r user " + user.getEmail());

        tokenRepository.deleteByAccountTypeAndAccountIdAndPurpose(
                AccountTypeVerificationToken.PLATFORM_OWNER,
                user.getId(),
                VerificationPurpose.PLATFORM_NEW_REGISTRACTION
        );

        String rawToken = TokenUtils.generateToken();

        OwnerVerificationToken verificationToken = new OwnerVerificationToken();

        verificationToken.setAccountType(
                AccountTypeVerificationToken.PLATFORM_OWNER
        );
        verificationToken.setAccountId(user.getId());

        verificationToken.setPurpose(
                VerificationPurpose.PLATFORM_NEW_REGISTRACTION
        );

        verificationToken.setTokenHash(
                TokenUtils.hashToken(rawToken)
        );
        verificationToken.setExpiresAt(
                LocalDateTime.now().plusMinutes(TOKEN_EXPIRY_Minute)
        );



        tokenRepository.save(verificationToken);


        emailService.sendVerificationEmail(
                "tatvaaditya@gmail.com",
                rawToken
        );
    }

    //create and send otp
    @Transactional
    public void createOTPRequest(PlatformOwner user) {

        System.out.println("Now otp will generated of r user " + user);

        // Remove previous verification credentials
        tokenRepository.deleteByAccountTypeAndAccountIdAndPurpose(
                AccountTypeVerificationToken.PLATFORM_OWNER,
                user.getId(),
                VerificationPurpose.PLATFORM_LOGIN_VERIFICATION
        );

        // Generate six-digit OTP
        String otp = String.format(
                "%06d",
                SECURE_RANDOM.nextInt(1_000_000)
        );
        OwnerVerificationToken verificationToken = new OwnerVerificationToken();

        verificationToken.setAccountType(
                AccountTypeVerificationToken.PLATFORM_OWNER
        );

        verificationToken.setAccountId(user.getId());

        verificationToken.setPurpose(
                VerificationPurpose.PLATFORM_LOGIN_VERIFICATION
        );

        verificationToken.setOtpHash(
                TokenUtils.hashToken(otp)
        );
        verificationToken.setExpiresAt(
                LocalDateTime.now().plusMinutes(TOKEN_EXPIRY_Minute)
        );

        tokenRepository.save(verificationToken);

        emailService.sendVerificationOTPToEmail(
                "tatvaaditya@gmail.com",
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
                       AccountTypeVerificationToken.PLATFORM_OWNER
               ).orElseThrow(() ->
                       new IllegalArgumentException("Invalid verification token")
               );

       if (verificationToken.getPurpose()
               != VerificationPurpose.PLATFORM_NEW_REGISTRACTION) {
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

       PlatformOwner user = platformOwnerRepository
               .findById(verificationToken.getAccountId())
               .orElseThrow(() ->
                       new IllegalArgumentException("User not found")
               );

       user.setEnabled(true);

       platformOwnerRepository.save(user);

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

        PlatformOwner user = platformOwnerRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        if (!user.isEnabled()) {
            throw new IllegalStateException(
                    "Your platform owner account is disabled"
            );
        }

        String otpHash = TokenUtils.hashToken(otpCode.otp());

        OwnerVerificationToken verificationToken =
                tokenRepository.findByOtpHashAndAccountTypeAndAccountId(
                        otpHash,
                        AccountTypeVerificationToken.PLATFORM_OWNER,
                        user.getId()
                ).orElseThrow(() ->
                        new IllegalArgumentException("Invalid verification code")
                );

        if (verificationToken.getPurpose()
                != VerificationPurpose.PLATFORM_LOGIN_VERIFICATION) {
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

        // Consume OTP
        verificationToken.setUsedAt(now);

        tokenRepository.save(verificationToken);

        // Generate JWT only after successful OTP verification
        String token = jwtService.generateToken(
                user.getEmail(),
                "PLATFORM_OWNER"
        );

        return new OwnerAuthResponse(
                token,
                "Bearer",
                user.getId(),
                user.getName(),
                user.getEmail(),
                "PLATFORM ADMIN"
        );
    }

   /* @Transactional
    public void resendVerificationEmail(String email) {

        Optional<User> user = userRepository.findByEmail(email);

        sendVerificationLink(email);



    }

    @Transactional
    public void resendVerificationOtpEmail(String email) {

        System.out.println("Request is seding for otp for " + email);

        userRepository.findByEmail(email);


        sendVerificationOtp(email);


    }  */


}
