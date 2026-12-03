package main.java.com.platform.ecom.auth.repository;

import main.java.com.platform.ecom.auth.entity.PasswordResetToken;
import main.java.com.platform.ecom.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;


@Repository
public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    void deleteByUser(User user);

    void deleteByExpiresAtBefore(LocalDateTime time);
}
