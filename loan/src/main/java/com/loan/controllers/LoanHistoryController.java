package com.loan.controllers;

import com.loan.config.JwtService;
import com.loan.dto.ApiResponse;
import com.loan.entities.Emi;
import com.loan.entities.Loan;
import com.loan.entities.User;
import com.loan.repository.EmiRepository;
import com.loan.repository.LoanRepository;
import com.loan.repository.UserRepository;
import com.loan.services.PaymentService;
import com.loan.services.TransactionService;
import com.loan.services.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user/loan-history")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER','ADMIN')")
public class LoanHistoryController {
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final LoanRepository loanRepository;
    private final EmiRepository emiRepository;
    private final PaymentService paymentService;
    private final TransactionService transactionService;
    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<ApiResponse> getUserLoans(@RequestHeader("Authorization") String token) {
        String email = jwtService.extractUsername(token.substring(7));
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<Loan> loans = loanRepository.findByUserOrderByCreatedAtDesc(user);
        return ResponseEntity.ok(new ApiResponse("User loans", true, loans));
    }

    @GetMapping("/{loanId}/emis")
    public ResponseEntity<ApiResponse> getLoanEmis(@PathVariable Long loanId, @RequestHeader("Authorization") String token) {
        List<Emi> emis = emiRepository.findByLoanIdAndPaidFalse(loanId);
        return ResponseEntity.ok(new ApiResponse("emis", true, emis));
    }

    @PostMapping("/{loanId}/pay")
    public ResponseEntity<ApiResponse> payEmi(@PathVariable Long loanId, @RequestBody Map<String, Object> body, @RequestHeader("Authorization") String token) {
        // body must contain "amount" (Double)
        Double amount = Double.valueOf(body.get("amount").toString());
        try {
            var order = paymentService.createOrder(amount, "emi_receipt_" + System.currentTimeMillis());
            return ResponseEntity.ok(new ApiResponse("Order created", true, Map.of(
                    "orderId", order.get("id"),
                    "razorpayKey", System.getenv("RAZORPAY_KEY_ID") != null ? System.getenv("RAZORPAY_KEY_ID") : "" // frontend uses this key
            )));
        } catch (Exception ex) {
            return ResponseEntity.status(500).body(new ApiResponse("Error creating order", false, ex.getMessage()));
        }
    }
}
