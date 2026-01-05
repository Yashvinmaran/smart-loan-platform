package com.loan.dto;

//PaymentRequest.java


import lombok.Data;

import java.time.LocalDateTime;

public class PaymentRequest {
    private int amount;
    private String currency;
    private String username;
    private Long emiId;
    private Long loanId;
    private String userId;

    public int getAmount() {
        return amount;
    }
    public void setAmount(int amount) {
        this.amount = amount;
    }
    public String getCurrency() {
        return currency;
    }
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    public Long getEmiId() {
        return emiId;
    }

    public void setEmiId(Long emiId) {
        this.emiId = emiId;
    }

    public Long getLoanId() {
        return loanId;
    }

    public void setLoanId(Long loanId) {
        this.loanId = loanId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Data
    static
    class LoanSummaryDto {
        private Long id;
        private double amount;
        private int tenure;
        private double interestRate;
        private String purpose;
        private String status;
        private LocalDateTime createdAt;
        private int totalEmis;
        private int paidEmis;
        private int pendingEmis;
    }
}



