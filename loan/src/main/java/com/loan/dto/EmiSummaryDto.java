package com.loan.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmiSummaryDto {
    private Long id;
    private double amount;
    private LocalDate dueDate;
    private String status;
    private Long loanId;
    private String loanPurpose;
}
