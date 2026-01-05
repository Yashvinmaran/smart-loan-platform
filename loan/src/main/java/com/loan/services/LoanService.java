package com.loan.services;

import com.loan.dto.LoanApplicationRequest;
import com.loan.dto.LoanRequest;
import com.loan.entities.Emi;
import com.loan.entities.Loan;
import com.loan.enums.LoanStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface LoanService {
    Loan applyLoan(String userId, LoanRequest req);
    Loan applyForLoan(LoanApplicationRequest request, String userId);
    List<Loan> getUserLoans(String userId);
    Page<Loan> getAllLoans(Pageable pageable, LoanStatus status);
    Loan updateLoanStatus(Long loanId, LoanStatus status, String adminComments);
    List<Emi> getPendingEmis();

    // User Dashboard Methods
    Map<String, Object> getUserDashboard(String userId);
    List<Emi> getUserEmis(String userId);
    List<Emi> getUserEmiHistory(String userId);
    Map<String, Object> getUserEmiStats(String userId);
}




