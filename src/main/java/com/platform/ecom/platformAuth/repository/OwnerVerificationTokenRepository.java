package com.platform.ecom.platformAuth.repository;

import com.platform.ecom.platformAuth.entity.AccountTypeVerificationToken;
import com.platform.ecom.platformAuth.entity.OwnerVerificationToken;
import com.platform.ecom.platformAuth.entity.VerificationPurpose;
import org.checkerframework.checker.units.qual.A;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface OwnerVerificationTokenRepository
                         extends JpaRepository<OwnerVerificationToken , Long> {

    // Find verification token using its hashed link token
    Optional<OwnerVerificationToken> findByTokenHashAndAccountTypeAndPurpose(
            String tokenHash,
            AccountTypeVerificationToken accountType,
            VerificationPurpose purpose
    );

    // Find OTP using account identity and verification purpose
    Optional<OwnerVerificationToken> findByOtpHashAndAccountTypeAndAccountIdAndPurpose(
            String otpHash,
            AccountTypeVerificationToken accountType,
            Long accountId,
            VerificationPurpose purpose
    );

    // Delete previous verification credentials for an account and purpose
    void deleteByAccountTypeAndAccountIdAndPurpose(
            AccountTypeVerificationToken accountType,
            Long accountId,
            VerificationPurpose purpose
    );

    // Delete all verification credentials for an account
    void deleteByAccountTypeAndAccountId(
            AccountTypeVerificationToken accountType,
            Long accountId
    );

    Optional<OwnerVerificationToken> findByTokenHashAndAccountType(
            String tokenHash,
            AccountTypeVerificationToken accountType
    );

    Optional<OwnerVerificationToken>
    findByOtpHashAndAccountTypeAndAccountId(
            String otpHash,
            AccountTypeVerificationToken accountType,
            Long accountId
    );
}
