package com.loan.dto;

import com.loan.enums.LoanStatus;
import lombok.Data;

@Data
public class LoanStatusUpdateRequest {
    private LoanStatus status;
    private String adminComments;
}





