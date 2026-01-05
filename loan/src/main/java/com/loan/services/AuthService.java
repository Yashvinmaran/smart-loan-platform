package com.loan.services;

import com.loan.dto.LoginRequest;
import com.loan.dto.RegisterRequest;
import com.loan.entities.User;
import com.loan.enums.Role;
import com.loan.repository.UserRepository;
import com.loan.config.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
    private static final Pattern MOBILE_PATTERN = Pattern.compile("^\\(?\\d{3}\\)?[-\\s.]?\\d{3}[-\\s.]?\\d{4}$");;

    public String register(RegisterRequest req) {
        log.info("Registering user: {}", req.getEmail());
        // Validate inputs
        if (req.getName() == null || req.getName().isEmpty()) {
            log.error("Registration failed: Name is required");
            throw new IllegalArgumentException("Name is required");
        }
        if (req.getEmail() == null || !EMAIL_PATTERN.matcher(req.getEmail()).matches()) {
            log.error("Registration failed: Invalid email");
            throw new IllegalArgumentException("Invalid email format");
        }
        if (req.getMobile() == null || !MOBILE_PATTERN.matcher(req.getMobile()).matches()) {
            log.error("Registration failed: Invalid mobile number");
            throw new IllegalArgumentException("Invalid mobile number (10 digits required)");
        }
        if (req.getPassword() == null || req.getPassword().length() < 6) {
            log.error("Registration failed: Password too short");
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
        if (req.getPan() == null || req.getPan().isEmpty()) {
            log.error("Registration failed: PAN required");
            throw new IllegalArgumentException("PAN is required");
        }
        if (req.getAadhar() == null || req.getAadhar().isEmpty()) {
            log.error("Registration failed: Aadhar required");
            throw new IllegalArgumentException("Aadhar is required");
        }
        if (req.getCibilScore() == null || req.getCibilScore().isEmpty()) {
            log.error("Registration failed: CIBIL score required");
            throw new IllegalArgumentException("CIBIL score is required");
        }
        if (userRepo.findByEmail(req.getEmail()).isPresent()) {
            log.error("Registration failed: Email already exists");
            throw new IllegalArgumentException("Email already exists");
        }
        if (userRepo.findByMobile(req.getMobile()).isPresent()) {
            log.error("Registration failed: Mobile already exists");
            throw new IllegalArgumentException("Mobile already exists");
        }

        User user = new User(null, req.getName(), req.getEmail(), req.getMobile(),
                encoder.encode(req.getPassword()), req.getCibilScore(), req.getPan(),
                req.getAadhar(), Role.USER, new ArrayList<>(), new ArrayList<>(), null, null, true);
        user = userRepo.save(user);
        log.info("User registered successfully: {}", user.getEmail());
        return jwtService.generateToken(user.getEmail(), user.getRole().name(), user.getId());
    }

    public String login(LoginRequest req) {
        log.info("Login attempt for: {}", req.getEmail() != null ? req.getEmail() : req.getMobile());
        User user;
        if (req.getEmail() != null && !req.getEmail().isEmpty()) {
            if (!EMAIL_PATTERN.matcher(req.getEmail()).matches()) {
                log.error("Login failed: Invalid email format");
                throw new IllegalArgumentException("Invalid email format");
            }
            user = userRepo.findByEmail(req.getEmail())
                    .orElseThrow(() -> {
                        log.error("Login failed: User not found with email {}", req.getEmail());
                        return new RuntimeException("User not found");
                    });
        } else if (req.getMobile() != null && !req.getMobile().isEmpty()) {
            if (!MOBILE_PATTERN.matcher(req.getMobile()).matches()) {
                log.error("Login failed: Invalid mobile format");
                throw new IllegalArgumentException("Invalid mobile number (10 digits required)");
            }
            user = userRepo.findByMobile(req.getMobile())
                    .orElseThrow(() -> {
                        log.error("Login failed: User not found with mobile {}", req.getMobile());
                        return new RuntimeException("User not found");
                    });
        } else {
            log.error("Login failed: Email or mobile required");
            throw new IllegalArgumentException("Email or mobile required");
        }
        if (!encoder.matches(req.getPassword(), user.getPassword())) {
            log.error("Login failed: Invalid credentials for {}", user.getEmail());
            throw new RuntimeException("Invalid credentials");
        }
        log.info("User logged in successfully: {}", user.getEmail());
        return jwtService.generateToken(user.getEmail(), user.getRole().name(), user.getId());
    }
}



