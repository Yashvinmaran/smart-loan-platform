package com.loan.services.impl;

import com.loan.dto.AdminDashboardDto;
import com.loan.entities.Loan;
import com.loan.entities.User;
import com.loan.entities.Emi;
import com.loan.enums.LoanStatus;
import com.loan.enums.Role;
import com.loan.repository.LoanRepository;
import com.loan.repository.UserRepository;
import com.loan.repository.EmiRepository;
import com.loan.services.DashboardService;
import com.loan.services.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {
    private final UserRepository userRepository;
    private final LoanRepository loanRepository;
    private final EmiRepository emiRepository;
    private final TransactionService transactionService;

    @Override
    public AdminDashboardDto getAdminDashboard() {
        long totalUsers = userRepository.count();
        List<Loan> allLoans = loanRepository.findAll();
        List<User> allUsers = userRepository.findAll();
        List<Emi> allEmis = emiRepository.findAll();

        long totalLoans = allLoans.size();
        double totalLoanAmount = allLoans.stream().mapToDouble(l -> l.getAmount()).sum();
        double totalDisbursed = transactionService.getTotalDisbursed();
        double totalReceived = transactionService.getTotalReceived();
        long pendingApplications = allLoans.stream().filter(l -> l.getStatus() == LoanStatus.PENDING).count();
        long approvedLoans = allLoans.stream().filter(l -> l.getStatus() == LoanStatus.APPROVED).count();
        long rejectedLoans = allLoans.stream().filter(l -> l.getStatus() == LoanStatus.REJECTED).count();

        long totalEmis = allEmis.size();
        long pendingEmis = allEmis.stream().filter(e -> e.getStatus().equals("PENDING")).count();
        long paidEmis = allEmis.stream().filter(e -> e.getStatus().equals("PAID")).count();

        // Loans by month (last 12 months)
        Map<String, Long> loansByMonth = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM yyyy");
        LocalDate now = LocalDate.now();
        for (int i = 11; i >= 0; i--) {
            LocalDate month = now.minusMonths(i);
            String key = month.format(formatter);
            long count = allLoans.stream()
                .filter(l -> l.getCreatedAt() != null &&
                        l.getCreatedAt().getMonth() == month.getMonth() &&
                        l.getCreatedAt().getYear() == month.getYear())
                .count();
            loansByMonth.put(key, count);
        }

        // Loan amounts by status
        Map<String, Double> loanAmountsByStatus = new HashMap<>();
        loanAmountsByStatus.put("APPROVED", allLoans.stream()
            .filter(l -> l.getStatus() == LoanStatus.APPROVED)
            .mapToDouble(Loan::getAmount).sum());
        loanAmountsByStatus.put("PENDING", allLoans.stream()
            .filter(l -> l.getStatus() == LoanStatus.PENDING)
            .mapToDouble(Loan::getAmount).sum());
        loanAmountsByStatus.put("REJECTED", allLoans.stream()
            .filter(l -> l.getStatus() == LoanStatus.REJECTED)
            .mapToDouble(Loan::getAmount).sum());

        // Users by role
        Map<String, Long> usersByRole = new HashMap<>();
        usersByRole.put("ADMIN", allUsers.stream().filter(u -> u.getRole() == Role.ADMIN).count());
        usersByRole.put("USER", allUsers.stream().filter(u -> u.getRole() == Role.USER).count());

        AdminDashboardDto dto = new AdminDashboardDto();
        dto.setTotalUsers(totalUsers);
        dto.setTotalLoans(totalLoans);
        dto.setTotalLoanAmount(totalLoanAmount);
        dto.setTotalDisbursed(totalDisbursed);
        dto.setTotalReceived(totalReceived);
        dto.setPendingApplications(pendingApplications);
        dto.setApprovedLoans(approvedLoans);
        dto.setRejectedLoans(rejectedLoans);
        dto.setTotalEmis(totalEmis);
        dto.setPendingEmis(pendingEmis);
        dto.setPaidEmis(paidEmis);
        dto.setLoansByMonth(loansByMonth);
        dto.setLoanAmountsByStatus(loanAmountsByStatus);
        dto.setUsersByRole(usersByRole);
        return dto;
    }
}
