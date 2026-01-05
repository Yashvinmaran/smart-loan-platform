package com.loan.controllers;

import com.loan.dto.ApiResponse;
import com.loan.services.PasswordRecoveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/password")
@RequiredArgsConstructor
public class PasswordRecoveryController {

    private final PasswordRecoveryService passwordRecoveryService;

    // ✅ Step 1: Request reset link
    @PostMapping("/forgot")
    public ResponseEntity<ApiResponse> forgotPassword(@RequestParam String email) {
        passwordRecoveryService.sendPasswordResetLink(email);
        return ResponseEntity.ok(new ApiResponse("Password reset link sent to email", true, null));
    }

    // ✅ Step 2: Reset password with token
    @PostMapping("/reset")
    public ResponseEntity<ApiResponse> resetPassword(
            @RequestParam String token,
            @RequestParam String newPassword) {
        passwordRecoveryService.resetPassword(token, newPassword);
        return ResponseEntity.ok(new ApiResponse("Password reset successful", true, null));
    }
}
