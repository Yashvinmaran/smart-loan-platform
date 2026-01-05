package com.loan.controllers;

import com.loan.config.JwtService;
import com.loan.dto.ApiResponse;
import com.loan.dto.PaymentRequest;
import com.loan.dto.PaymentVerificationRequest;
import com.loan.entities.Emi;
import com.loan.entities.User;
import com.loan.enums.LoanStatus;
import com.loan.repository.EmiRepository;
import com.loan.repository.UserRepository;
import com.loan.services.LoanService;
import com.loan.services.NotificationService;
import com.loan.services.TransactionService;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final RazorpayClient razorpayClient;
    private final LoanService loanService;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final EmiRepository emiRepository;
    private final TransactionService transactionService;
    private final NotificationService notificationService;

    @Value("${razorpay.key}")
    private String razorpayKeyId;

    @Value("${razorpay.secret}")
    private String razorpayKeySecret;

    /**
     * 🔹 User pays EMI using Razorpay
     */
    @PostMapping("/emi/pay")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse> payEmi(
            @RequestBody PaymentRequest paymentRequest,
            @RequestHeader("Authorization") String token) {

        try {
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", paymentRequest.getAmount() * 100); // in paise
            orderRequest.put("currency", paymentRequest.getCurrency());
            orderRequest.put("receipt", "emi_" + paymentRequest.getEmiId());

            Order order = razorpayClient.orders.create(orderRequest);

            return ResponseEntity.ok(new ApiResponse(
                    "EMI payment initiated successfully",
                    true,
                    Map.of(
                            "orderId", order.get("id"),
                            "razorpayKey", razorpayKeyId
                    )
            ));

        } catch (RazorpayException e) {
            log.error("Failed to initiate EMI payment: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("Error initiating EMI payment", false, null));
        }
    }

    /**
     * 🔹 Verify EMI payment
     */
    @PostMapping("/emi/verify")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse> verifyEmiPayment(
            @RequestBody PaymentVerificationRequest request,
            @RequestHeader("Authorization") String token) {

        try {
            JSONObject attributes = new JSONObject();
            attributes.put("razorpay_order_id", request.getRazorpayOrderId());
            attributes.put("razorpay_payment_id", request.getRazorpayPaymentId());
            attributes.put("razorpay_signature", request.getRazorpaySignature());

            boolean isValid = Utils.verifyPaymentSignature(attributes, razorpayKeySecret);

            if (!isValid) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse("Invalid payment signature", false, null));
            }

            String email = jwtService.extractUsername(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));

            Emi emi = emiRepository.findById(request.getEmiId())
                    .orElseThrow(() -> new IllegalArgumentException("EMI not found"));

            emi.setPaid(true);
            emiRepository.save(emi);

            transactionService.recordTransaction(
                    user.getId(),
                    emi.getLoan().getId(),
                    emi.getAmount(),
                    "INR",
                    "EMI_PAYMENT",
                    "Paid via Razorpay: " + request.getRazorpayPaymentId(),
                    request.getRazorpayPaymentId()
            );

            notificationService.createNotification(
                    user.getId(),
                    "EMI Paid",
                    "Your EMI of ₹" + emi.getAmount() +
                            " has been received. Payment ID: " + request.getRazorpayPaymentId()
            );

            return ResponseEntity.ok(new ApiResponse("Payment verified successfully", true, null));

        } catch (RazorpayException e) {
            log.error("Payment verification failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("Payment verification error", false, null));
        }
    }

    /**
     * 🔹 Admin disburses loan to customer using Razorpay
     */
    @PostMapping("/loan/pay")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> payLoan(
            @RequestBody PaymentRequest paymentRequest,
            @RequestHeader("Authorization") String token) {

        try {
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", paymentRequest.getAmount() * 100); // in paise
            orderRequest.put("currency", paymentRequest.getCurrency());
            orderRequest.put("receipt", "loan_" + paymentRequest.getLoanId());

            Order order = razorpayClient.orders.create(orderRequest);

            return ResponseEntity.ok(new ApiResponse(
                    "Loan disbursement initiated successfully",
                    true,
                    Map.of(
                            "orderId", order.get("id"),
                            "razorpayKey", razorpayKeyId
                    )
            ));

        } catch (RazorpayException e) {
            log.error("Failed to initiate loan disbursement: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("Error initiating loan disbursement", false, null));
        }
    }

    /**
     * 🔹 Verify loan disbursement
     */
    @PostMapping("/loan/verify")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> verifyLoanPayment(
            @RequestBody PaymentVerificationRequest request,
            @RequestHeader("Authorization") String token) {

        try {
            JSONObject attributes = new JSONObject();
            attributes.put("razorpay_order_id", request.getRazorpayOrderId());
            attributes.put("razorpay_payment_id", request.getRazorpayPaymentId());
            attributes.put("razorpay_signature", request.getRazorpaySignature());

            boolean isValid = Utils.verifyPaymentSignature(attributes, razorpayKeySecret);

            if (!isValid) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse("Invalid payment signature", false, null));
            }

            // Update loan status to APPROVED or disbursed
            loanService.updateLoanStatus(request.getLoanId(), LoanStatus.APPROVED, "Loan disbursed via Razorpay");

            transactionService.recordTransaction(
                    request.getUserId(),
                    request.getLoanId(),
                    request.getAmount(),
                    "INR",
                    "LOAN_DISBURSEMENT",
                    "Disbursed via Razorpay: " + request.getRazorpayPaymentId(),
                    request.getRazorpayPaymentId()
            );

            notificationService.createNotification(
                    request.getUserId(),
                    "Loan Disbursed",
                    "Your loan of ₹" + request.getAmount() +
                            " has been disbursed. Payment ID: " + request.getRazorpayPaymentId()
            );

            return ResponseEntity.ok(new ApiResponse("Loan disbursed successfully", true, null));

        } catch (RazorpayException e) {
            log.error("Loan disbursement verification failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("Loan disbursement verification error", false, null));
        }
    }

    /**
     * 🔹 Admin disburses loan to customer (old method, keep for compatibility)
     */
    @PostMapping("/loan/disburse/{loanId}/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> disburseLoan(
            @PathVariable Long loanId,
            @PathVariable String userId,
            @RequestParam double amount) {

        try {
            // (For real: RazorpayX Payouts API, here just simulate)
            transactionService.recordTransaction(
                    userId,
                    loanId,
                    amount,
                    "INR",
                    "LOAN_DISBURSEMENT",
                    "Loan amount credited",
                    null
            );

            notificationService.createNotification(
                    userId,
                    "Loan Disbursed",
                    "Loan of ₹" + amount + " has been credited to your account."
            );

            return ResponseEntity.ok(new ApiResponse("Loan disbursed successfully", true, null));

        } catch (Exception e) {
            log.error("Loan disbursement failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("Loan disbursement error", false, null));
        }
    }
}
