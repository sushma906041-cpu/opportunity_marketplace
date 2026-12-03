
package main.java.com.platform.ecom.auth.repository;


import main.java.com.platform.ecom.auth.entity.User;
import main.java.com.platform.ecom.auth.entity.VerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;


@Repository
public interface VerificationTokenRepository
        extends JpaRepository<VerificationToken, Long> {

    Optional<VerificationToken> findByTokenHash(String tokenHash);

    void deleteByUser(User user);

    void deleteByExpiresAtBefore(LocalDateTime time);

    Optional<VerificationToken> findByOtpHashAndUser_Email(
            String otpHash,
            String email
    );
}
