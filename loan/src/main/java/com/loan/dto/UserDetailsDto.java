package com.loan.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDetailsDto {
    private String id;
    private String name;
    private String email;
    private String mobile;
    private String cibilScore;
    private String pan;
    private String aadhar;
    private String role;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Loan statistics
    private int totalLoans;
    private int approvedLoans;
    private int pendingLoans;
    private int rejectedLoans;
    private double totalLoanAmount;
    private double approvedLoanAmount;

    // EMI statistics
    private int totalEmis;
    private int paidEmis;
    private int pendingEmis;
    private double totalEmiAmount;
    private double paidEmiAmount;
    private double pendingEmiAmount;

    // Documents
    private int totalDocuments;

    // Detailed data
    private List<LoanSummaryDto> loans;
    private List<EmiSummaryDto> emis;
    private List<DocumentSummaryDto> documents;
}
