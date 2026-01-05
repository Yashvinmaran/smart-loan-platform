package com.loan.dto;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class AdminDashboardDto{
    private long totalUsers;
    private long totalLoans;
    private double totalLoanAmount;
    private double totalDisbursed;
    private double totalReceived;
    private long pendingApplications;
    private long approvedLoans;
    private long rejectedLoans;
    private long totalEmis;
    private long pendingEmis;
    private long paidEmis;
    private Map<String, Long> loansByMonth;
    private Map<String, Double> loanAmountsByStatus;
    private Map<String, Long> usersByRole;
}

