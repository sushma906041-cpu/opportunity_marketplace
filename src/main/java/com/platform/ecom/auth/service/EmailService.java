package com.platform.ecom.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final RestClient.Builder restClientBuilder;

    @Value("${resend.api-key}")
    private String apiKey;

    @Value("${resend.from-email}")
    private String fromEmail;

    @Value("${app.backend-url}")
    private String backendUrl;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    private void sendEmail(String email, String subject, String body) {

        RestClient client = restClientBuilder.build();

        client.post()
                .uri("https://api.resend.com/emails")
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "from", fromEmail,
                        "to", List.of(email),
                        "subject", subject,
                        "text", body
                ))
                .retrieve()
                .toBodilessEntity();
    }


    //Send Verification link
        public void sendVerificationEmail(String email, String token) {


            String verificationLink =
                   backendUrl +  "/api/auth/verify-email?token=" + token;

            sendEmail(
                    email,
                    "Verify your e-commerce account",
                    "Welcome!\n\n" +
                            "Please verify your email address using this link:\n" +
                            verificationLink +
                            "\n\nThis link expires in 10 minutes."
            );

        }

    // Send verification OTP
    public void sendVerificationOTPToEmail(String email, String otp) {

        sendEmail(
                email,
                "Verify your e-commerce account",
                "Welcome!\n\n" +
                        "Your email verification code is:\n\n" +
                        otp + "\n\n" +
                        "This code expires in 10 minutes."
        );
    }

    // Password reset email
    public void sendPasswordResetEmail(String email, String token) {

        String resetLink =
                frontendUrl + "/reset-password?token=" + token;

        sendEmail(
                email,
                "Reset your password",
                "We received a request to reset your password.\n\n" +
                        "Open this link to set a new password:\n" +
                        resetLink +
                        "\n\nThis link expires in 10 minutes.\n\n" +
                        "If you did not request this, you can ignore this email."
        );
    }

    // Password reset using OTP
    public void sendPasswordResetOTPToEmail(String email, String otp) {

        sendEmail(
                email,
                "Password reset OTP",
                "Your password reset code is:\n\n" +
                        otp + "\n\n" +
                        "This code expires in 10 minutes."
        );
    }
}


