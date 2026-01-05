package com.loan.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

// LoanApplicationRequest.java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanApplicationRequest {
    @NotNull(message = "Amount is required")
    @Min(value = 5000, message = "Amount must be at least 5000")
    private Double amount;

    @NotNull(message = "Tenure is required")
    @Min(value = 1, message = "Tenure must be at least 1 month")
    @Max(value = 60, message = "Tenure cannot exceed 60 months")
    private Integer tenure;

    @NotNull(message = "Interest rate is required")
    @DecimalMin(value = "0.1", message = "Interest rate must be at least 0.1%")
    private Double interestRate;

    @Data
    static
    class EmiSummaryDto {
        private Long id;
        private double amount;
        private LocalDate dueDate;
        private String status;
        private Long loanId;
        private String loanPurpose;
    }
}




