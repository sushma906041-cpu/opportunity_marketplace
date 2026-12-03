package main.java.com.platform.ecom.auth.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

        private final JavaMailSender mailSender;

        @Value("${spring.mail.username}")
        private String fromEmail;

       @Value("${app.backend-url}")
        private String backendUrl;

       @Value(("${app.frontend-url"))
       private String frontendUrl;

        @Value("${spring.mail.password}")
        private String smtpPassword;


    @PostConstruct
    public void checkMailConfiguration() {
        System.out.println("SMTP username: " + fromEmail);
        System.out.println("Password configured: " +
                (smtpPassword != null && !smtpPassword.isBlank()));
        System.out.println("Password length: " +
                (smtpPassword == null ? 0 : smtpPassword.length()));
    }


        //Send Verification link
        public void sendVerificationEmail(String email, String token) {


            String verificationLink =
                   backendUrl +  "/api/auth/verify-email?token=" + token;

            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("Verify your e-commerce account");

            message.setText(
                    "Welcome!\n\n" +
                            "Please verify your email address using this link:\n" +
                            verificationLink +
                            "\n\nThis link expires in 10 minute." +
                            "\n\n This message is geneation for testing perpose for owr software"
            );

            mailSender.send(message);
        }

    // Send verification OTP
    public void sendVerificationOTPToEmail(String email, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(email);
        message.setSubject("Verify your e-commerce account");

        message.setText(
                "Welcome!\n\n" +
                        "Welcome!\n\n" +
                        "Your email verification code is:\n\n" +
                        otp + "\n\n" +
                        "This code expires in 10 minutes.\n\n" +
                        "\n\n This message is geneation for testing perpose for owr software"
        );

        mailSender.send(message);
    }

       //password reset email
        public void sendPasswordResetEmail(String email, String token) {

            String resetLink =
                   frontendUrl +  "/reset-password?token=" + token;

            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("Reset your password");

            message.setText(
                    "We received a request to reset your password.\n\n" +
                            "Open this link to set a new password:\n" +
                            resetLink +
                            "\n\nThis link expires in 10 minutes.\n\n" +
                            "If you did not request this, you can ignore this email."
            );

            mailSender.send(message);
        }

        //password reset using otp
        // Send verification OTP
        public void sendPasswordResetOTPToEmail(String email, String otp) {

            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("Verify your e-commerce account");

            message.setText(
                    "Welcome!\n\n" +
                            "Welcome!\n\n" +
                            "Your email verification code is:\n\n" +
                            otp + "\n\n" +
                            "This code expires in 10 minutes.\n\n" +
                            "\n\n This message is geneation for testing perpose for owr software"
            );

            mailSender.send(message);
        }


}
