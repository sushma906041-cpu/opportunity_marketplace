
package com.platform.ecom.auth.repository;


import com.platform.ecom.auth.entity.User;
import com.platform.ecom.auth.entity.VerificationToken;
import com.platform.ecom.website.website.entity.WebsiteUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;


@Repository
public interface VerificationTokenRepository
        extends JpaRepository<VerificationToken, Long> {






    Optional<VerificationToken> findByTokenHash(String tokenHash);

    Optional<VerificationToken> findByOtpHashAndUser_Email(
            String otpHash,
            String email
    );

    Optional<VerificationToken> findByOtpHashAndUser_EmailAndWebsiteUser_Website_Id(
            String otpHash,
            String email,
            Long websiteId
    );

    Optional<VerificationToken> findByTokenHashAndWebsiteUser_Website_Id(
            String tokenHash,
            Long websiteId
    );

    void deleteByUser(User user);

    void deleteByWebsiteUserAndTokenHashIsNotNull(
            WebsiteUser websiteUser
    );

    void deleteByWebsiteUserAndOtpHashIsNotNull(
            WebsiteUser websiteUser
    );

    void deleteByExpiresAtBefore(LocalDateTime time);
}
