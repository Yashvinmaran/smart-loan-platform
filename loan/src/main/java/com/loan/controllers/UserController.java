package com.loan.controllers;

import com.loan.config.JwtService;
import com.loan.dto.ApiResponse;
import com.loan.dto.LoanRequest;
import com.loan.entities.DocumentEntity;
import com.loan.entities.Emi;
import com.loan.entities.Loan;
import com.loan.entities.Transaction;
import com.loan.entities.User;
import com.loan.repository.DocumentRepository;
import com.loan.repository.EmiRepository;
import com.loan.repository.TransactionRepository;
import com.loan.repository.UserRepository;
import com.loan.services.DocumentService;
import com.loan.services.LoanService;
import com.loan.services.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    private final LoanService loanService;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final DocumentRepository documentRepository;
    private final DocumentService documentService;
    private final EmiRepository emiRepository;
    private final TransactionRepository transactionRepository;
    private final NotificationService notificationService;

    @PostMapping(value = "/apply-loan", consumes = {"multipart/form-data"})
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse> applyLoan(
            @RequestHeader("Authorization") String token,
            @ModelAttribute LoanRequest req) {
        String email = jwtService.extractUsername(token.substring(7));
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
        Loan loan = loanService.applyLoan(user.getId(), req);
        return ResponseEntity.ok(new ApiResponse("Loan application submitted successfully", true, loan));
    }

    @GetMapping("/documents")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse> getUserDocuments(@RequestHeader("Authorization") String token) {
        String email = jwtService.extractUsername(token.substring(7));
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<DocumentEntity> documents = documentService.getUserDocuments(user.getId());
        return ResponseEntity.ok(new ApiResponse("Documents retrieved successfully", true, documents));
    }

    @PostMapping(value = "/documents/upload", consumes = {"multipart/form-data"})
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse> uploadDocument(
            @RequestHeader("Authorization") String token,
            @RequestParam("file") MultipartFile file,
            @RequestParam("type") String type) {
        String email = jwtService.extractUsername(token.substring(7));
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
        try {
            documentService.uploadDocument(file, user.getId(), type);
            return ResponseEntity.ok(new ApiResponse("Document uploaded successfully", true, null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse("Failed to upload document: " + e.getMessage(), false, null));
        }
    }

    @DeleteMapping("/documents/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse> deleteDocument(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id) {
        String email = jwtService.extractUsername(token.substring(7));
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
        DocumentEntity document = documentRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Document not found"));
        if (!document.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body(new ApiResponse("Unauthorized to delete this document", false, null));
        }
        documentRepository.delete(document);
        return ResponseEntity.ok(new ApiResponse("Document deleted successfully", true, null));
    }

    @GetMapping("/loans")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse> getUserLoans(@RequestHeader("Authorization") String token) {
        String email = jwtService.extractUsername(token.substring(7));
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
        var loans = loanService.getUserLoans(user.getId());
        return ResponseEntity.ok(new ApiResponse("Loans retrieved successfully", true, loans));
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse> getUserDashboard(@RequestHeader("Authorization") String token) {
        String email = jwtService.extractUsername(token.substring(7));
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
        var dashboard = loanService.getUserDashboard(user.getId());
        return ResponseEntity.ok(new ApiResponse("Dashboard data retrieved successfully", true, dashboard));
    }


    @GetMapping("/emis")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse> getUserEmis(@RequestHeader("Authorization") String token) {
        String email = jwtService.extractUsername(token.substring(7));
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
        var emis = loanService.getUserEmis(user.getId());
        return ResponseEntity.ok(new ApiResponse("EMIs retrieved successfully", true, emis));
    }

    @GetMapping("/emis/history")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse> getUserEmiHistory(@RequestHeader("Authorization") String token) {
        String email = jwtService.extractUsername(token.substring(7));
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
        var emiHistory = loanService.getUserEmiHistory(user.getId());
        return ResponseEntity.ok(new ApiResponse("EMI history retrieved successfully", true, emiHistory));
    }

    @GetMapping("/emis/stats")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse> getUserEmiStats(@RequestHeader("Authorization") String token) {
        String email = jwtService.extractUsername(token.substring(7));
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
        var emiStats = loanService.getUserEmiStats(user.getId());
        return ResponseEntity.ok(new ApiResponse("EMI stats retrieved successfully", true, emiStats));
    }

    @GetMapping("/profile")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse> getUserProfile(@RequestHeader("Authorization") String token) {
        String email = jwtService.extractUsername(token.substring(7));
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Create profile response with user data
        var profileData = new java.util.HashMap<String, Object>();
        profileData.put("id", user.getId());
        profileData.put("name", user.getName());
        profileData.put("email", user.getEmail());
        profileData.put("mobile", user.getMobile());
        profileData.put("pan", user.getPan());
        profileData.put("aadhar", user.getAadhar());
        profileData.put("cibilScore", user.getCibilScore());
        profileData.put("role", user.getRole());
        profileData.put("createdAt", user.getCreatedAt());
        profileData.put("updatedAt", user.getUpdatedAt());
        profileData.put("active", user.getActive());

        return ResponseEntity.ok(new ApiResponse("Profile retrieved successfully", true, profileData));
    }

    @PutMapping("/profile")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse> updateUserProfile(
            @RequestHeader("Authorization") String token,
            @RequestBody java.util.Map<String, Object> updates) {
        String email = jwtService.extractUsername(token.substring(7));
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Update allowed fields
        if (updates.containsKey("name") && updates.get("name") != null) {
            user.setName((String) updates.get("name"));
        }
        if (updates.containsKey("mobile") && updates.get("mobile") != null) {
            user.setMobile((String) updates.get("mobile"));
        }
        if (updates.containsKey("pan") && updates.get("pan") != null) {
            user.setPan((String) updates.get("pan"));
        }
        if (updates.containsKey("aadhar") && updates.get("aadhar") != null) {
            user.setAadhar((String) updates.get("aadhar"));
        }

        userRepository.save(user);
        return ResponseEntity.ok(new ApiResponse("Profile updated successfully", true, user));
    }

    @PostMapping("/emis/{emiId}/pay")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse> payEmi(
            @RequestHeader("Authorization") String token,
            @PathVariable Long emiId,
            @RequestBody java.util.Map<String, Object> paymentData) {
        String email = jwtService.extractUsername(token.substring(7));
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Find the EMI
        Emi emi = emiRepository.findById(emiId).orElseThrow(() -> new IllegalArgumentException("EMI not found"));
        if (!emi.getLoan().getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body(new ApiResponse("Unauthorized to pay this EMI", false, null));
        }
        if (emi.getPaid()) {
            return ResponseEntity.badRequest().body(new ApiResponse("EMI already paid", false, null));
        }

        Double amount = Double.valueOf(paymentData.get("amount").toString());
        if (!amount.equals(emi.getAmount())) {
            return ResponseEntity.badRequest().body(new ApiResponse("Invalid payment amount", false, null));
        }

        // Mark EMI as paid
        emi.setPaid(true);
        emi.setPaidAt(java.time.LocalDateTime.now());
        emiRepository.save(emi);

        // Create transaction record
        Transaction transaction = Transaction.builder()
                .user(user)
                .loan(emi.getLoan())
                .amount(amount)
                .currency("INR")
                .type("EMI_PAYMENT")
                .status("SUCCESS")
                .remarks("EMI payment processed")
                .processedAt(java.time.LocalDateTime.now())
                .build();
        transactionRepository.save(transaction);

        // Send notification
        notificationService.createNotification(user.getId(), "EMI Payment Successful",
                "Your EMI of ₹" + amount + " has been paid successfully.");

        return ResponseEntity.ok(new ApiResponse("EMI paid successfully", true, null));
    }
}




