package com.loan.controllers;

import com.loan.config.JwtService;
import com.loan.dto.ApiResponse;
import com.loan.entities.Transaction;
import com.loan.repository.UserRepository;
import com.loan.services.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {
    private final JwtService jwtService;
    private final TransactionService transactionService;
    private final UserRepository userRepository;

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse> myTransactions(@RequestHeader("Authorization") String token) {
        String email = jwtService.extractUsername(token.substring(7));
        var user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<Transaction> txs = transactionService.getUserTransactions(user.getId());
        return ResponseEntity.ok(new ApiResponse("Transactions", true, txs));
    }
}
