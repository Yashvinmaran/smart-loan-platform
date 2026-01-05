package com.loan.services;

import com.loan.config.JwtService;
import com.loan.entities.User;
import com.loan.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PasswordRecoveryService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService; // assumes you already have one

    // ✅ Step 1: Generate reset link + send email
    public void sendPasswordResetLink(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + email));

        String token = jwtService.generatePasswordResetToken(email);

        // Example: http://localhost:8080/api/password/reset?token=...
        String resetLink = "http://localhost:8080/api/password/reset?token=" + token;

        emailService.sendEmail(
                email,
                "Password Reset Request",
                "Click the following link to reset your password (valid 15 minutes):\n" + resetLink
        );
    }

    // ✅ Step 2: Reset password if token valid
    public void resetPassword(String token, String newPassword) {
        String email = jwtService.extractUsername(token);

        if (!jwtService.validatePasswordResetToken(token, email)) {
            throw new IllegalArgumentException("Invalid or expired token");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + email));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}


