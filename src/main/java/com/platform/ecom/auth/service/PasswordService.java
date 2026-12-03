
package main.java.com.platform.ecom.auth.service;



import lombok.RequiredArgsConstructor;

import main.java.com.platform.ecom.auth.entity.PasswordResetToken;
import main.java.com.platform.ecom.auth.entity.User;
import main.java.com.platform.ecom.auth.repository.PasswordResetTokenRepository;
import main.java.com.platform.ecom.auth.repository.UserRepository;
import main.java.com.platform.ecom.auth.security.TokenUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PasswordService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    private static final long RESET_TOKEN_EXPIRY_MINUTES = 15;

    // 1. Forgot password
    @Transactional
    public void forgotPassword(String email) {

        userRepository.findByEmail(email)
                .filter(user ->
                        user.isEnabled() && user.isEmailVerified()
                )
                .ifPresent(this::createPasswordResetToken);
    }

    private void createPasswordResetToken(User user) {

        tokenRepository.deleteByUser(user);

        String rawToken = TokenUtils.generateToken();

        PasswordResetToken resetToken = new PasswordResetToken();

        resetToken.setUser(user);
        resetToken.setTokenHash(
                TokenUtils.hashToken(rawToken)
        );
        resetToken.setExpiresAt(
                LocalDateTime.now().plusMinutes(
                        RESET_TOKEN_EXPIRY_MINUTES
                )
        );

        tokenRepository.save(resetToken);

        emailService.sendPasswordResetEmail(
                user.getEmail(),
                rawToken
        );
    }

    // 2. Reset forgotten password
    @Transactional
    public void resetPassword(String rawToken, String newPassword) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException("Invalid reset token");
        }

        String tokenHash = TokenUtils.hashToken(rawToken);

        PasswordResetToken resetToken =
                tokenRepository.findByTokenHash(tokenHash)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid or expired reset token"
                                )
                        );

        if (resetToken.getUsedAt() != null ||
                !resetToken.getExpiresAt().isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Invalid or expired reset token"
            );
        }

        User user = resetToken.getUser();

        if (!user.isEnabled() || !user.isEmailVerified()) {
            throw new IllegalArgumentException(
                    "Account is not active"
            );
        }

        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new IllegalArgumentException(
                    "New password must be different from the current password"
            );
        }

        user.setPassword(passwordEncoder.encode(newPassword));

        resetToken.setUsedAt(LocalDateTime.now());

        // Invalidate all other reset tokens for this user.
        tokenRepository.deleteByUser(user);

        // Persist password update.
        userRepository.save(user);
    }

    // 3. Change password for authenticated user
    @Transactional
    public void changePassword(
            String email,
            String currentPassword,
            String newPassword
    ) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        if (!passwordEncoder.matches(
                currentPassword,
                user.getPassword()
        )) {
            throw new IllegalArgumentException(
                    "Current password is incorrect"
            );
        }

        if (passwordEncoder.matches(
                newPassword,
                user.getPassword()
        )) {
            throw new IllegalArgumentException(
                    "New password must be different from current password"
            );
        }

        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);

        // Invalidate all outstanding password reset tokens.
        tokenRepository.deleteByUser(user);
    }
}
