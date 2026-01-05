package com.loan.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanSummaryDto {
    private Long id;
    private double amount;
    private int tenure;
    private double interestRate;
    private String purpose;
    private String status;
    private LocalDateTime createdAt;

    // EMI counts
    private int totalEmis;
    private int paidEmis;
    private int pendingEmis;
}
