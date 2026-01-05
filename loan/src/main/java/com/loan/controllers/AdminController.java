package com.loan.controllers;

import com.loan.dto.AdminDashboardDto;
import com.loan.dto.ApiResponse;
import com.loan.dto.LoanStatusUpdateRequest;
import com.loan.dto.UserDetailsDto;
import com.loan.entities.DocumentEntity;
import com.loan.entities.Emi;
import com.loan.entities.Loan;
import com.loan.entities.User;
import com.loan.enums.LoanStatus;
import com.loan.services.AdminService;
import com.loan.services.DashboardService;
import com.loan.services.LoanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

// AdminController.java
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Slf4j
public class AdminController {
    private final AdminService adminService;
    private final LoanService loanService;
    private final DashboardService dashboardService;

    @GetMapping("/users")
    public ResponseEntity<ApiResponse> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<User> users = adminService.getAllUsers(PageRequest.of(page, size));

        return ResponseEntity.ok(new ApiResponse(
                "Users retrieved successfully",
                true,
                users
        ));
    }

    @GetMapping("/loans")
    public ResponseEntity<ApiResponse> getAllLoans(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) LoanStatus status) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Loan> loans = adminService.getAllLoans(pageable, status);

        return ResponseEntity.ok(new ApiResponse(
                "Loans retrieved successfully",
                true,
                loans
        ));
    }

    @GetMapping("/loans/pending")
    public ResponseEntity<ApiResponse> getPendingLoans(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Loan> loans = adminService.getAllLoans(pageable, LoanStatus.PENDING);

        return ResponseEntity.ok(new ApiResponse(
                "Pending loans retrieved successfully",
                true,
                loans
        ));
    }

    @GetMapping("/loans/verified")
    public ResponseEntity<ApiResponse> getVerifiedLoans(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Loan> loans = adminService.getAllLoans(pageable, LoanStatus.VERIFIED);

        return ResponseEntity.ok(new ApiResponse(
                "Verified loans retrieved successfully",
                true,
                loans
        ));
    }

    @GetMapping("/loans/new-verified")
    public ResponseEntity<ApiResponse> getNewVerifiedLoans(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Loan> loans = adminService.getAllLoans(pageable, LoanStatus.NEW_VERIFIED);

        return ResponseEntity.ok(new ApiResponse(
                "New verified loans retrieved successfully",
                true,
                loans
        ));
    }

    @GetMapping("/loans/approved")
    public ResponseEntity<ApiResponse> getApprovedLoans(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Loan> loans = adminService.getAllLoans(pageable, LoanStatus.APPROVED);

        return ResponseEntity.ok(new ApiResponse(
                "Approved loans retrieved successfully",
                true,
                loans
        ));
    }

    @PostMapping("/loans/{loanId}/pay-emi")
    public ResponseEntity<ApiResponse> payEmi(
            @PathVariable String loanId,
            @RequestBody Map<String, Object> request) {

        Double amount = Double.valueOf(request.get("amount").toString());
        adminService.payEmi(loanId, amount);

        return ResponseEntity.ok(new ApiResponse(
                "EMI payment processed successfully",
                true,
                null
        ));
    }

    @PatchMapping("/loans/{loanId}/status")
    public ResponseEntity<ApiResponse> updateLoanStatus(
            @PathVariable String loanId,
            @RequestBody LoanStatusUpdateRequest request) {

        Long loanIdLong;
        try {
            loanIdLong = Long.parseLong(loanId);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid loan ID format");
        }

        Loan updatedLoan = adminService.updateLoanStatus(
                loanIdLong,
                request.getStatus(),
                request.getAdminComments()
        );

        return ResponseEntity.ok(new ApiResponse(
                "Loan status updated successfully",
                true,
                updatedLoan
        ));
    }

    @GetMapping("/users/{userId}/documents")
    public ResponseEntity<ApiResponse> getUserDocuments(@PathVariable String userId) {
        List<DocumentEntity> documents = adminService.getUserDocuments(userId);

        return ResponseEntity.ok(new ApiResponse(
                "User documents retrieved successfully",
                true,
                documents
        ));
    }

    @PatchMapping("/users/{userId}/cibil")
    public ResponseEntity<ApiResponse> updateUserCibilScore(
            @PathVariable String userId,
            @RequestParam String newCibilScore) {

        User updatedUser = adminService.updateUserCibilScore(userId, newCibilScore);

        return ResponseEntity.ok(new ApiResponse(
                "CIBIL score updated successfully",
                true,
                updatedUser
        ));
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable String userId) {
        adminService.deleteUser(userId);

        return ResponseEntity.ok(new ApiResponse(
                "User deleted successfully",
                true,
                null
        ));
    }

    @GetMapping("/pending-emis")
    public ResponseEntity<ApiResponse> getPendingEmis() {
        List<Emi> pendingEmis = loanService.getPendingEmis();

        return ResponseEntity.ok(new ApiResponse(
                "Pending EMIs retrieved successfully",
                true,
                pendingEmis
        ));
    }

    @GetMapping("/dashboard/stats")
    public ResponseEntity<ApiResponse> getDashboardStats() {
        AdminDashboardDto dto = dashboardService.getAdminDashboard();
        return ResponseEntity.ok(new ApiResponse("Dashboard stats", true, dto));
    }

    @GetMapping("/users/{userId}/details")
    public ResponseEntity<ApiResponse> getUserDetails(@PathVariable String userId) {
        UserDetailsDto userDetails = adminService.getUserDetails(userId);
        return ResponseEntity.ok(new ApiResponse("User details retrieved successfully", true, userDetails));
    }


}




