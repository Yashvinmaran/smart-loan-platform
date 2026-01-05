package com.loan.services.impl;

import com.loan.dto.LoanApplicationRequest;
import com.loan.dto.LoanRequest;
import com.loan.entities.Emi;
import com.loan.entities.Loan;
import com.loan.entities.User;
import com.loan.enums.LoanStatus;
import com.loan.repository.EmiRepository;
import com.loan.repository.LoanRepository;
import com.loan.repository.UserRepository;
import com.loan.services.DocumentService;
import com.loan.services.EmailService;
import com.loan.services.LoanService;
import com.loan.util.EmiCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// LoanServiceImpl.java
@Service
@RequiredArgsConstructor
@Slf4j
public class LoanServiceImpl implements LoanService {
    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final EmiRepository emiRepository;
    private final DocumentService documentService;
    private final EmailService emailService;

    @Override
    public Loan applyLoan(String userId, LoanRequest req) {
        log.info("Applying loan for user ID: {}", userId);
        // Validate inputs
        if (req.getAmount() <= 0) {
            log.error("Loan application failed: Amount must be positive");
            throw new IllegalArgumentException("Loan amount must be positive");
        }
        if (req.getTenure() <= 0) {
            log.error("Loan application failed: Tenure must be positive");
            throw new IllegalArgumentException("Tenure must be positive");
        }
        // Interest rate validation removed as it's not in the form

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("Loan application failed: User not found with ID {}", userId);
                    return new IllegalArgumentException("User not found");
                });

        Loan loan = new Loan(null, req.getAmount(), req.getTenure(), 10.0, // Default interest rate
                LoanStatus.PENDING, user, new ArrayList<>());

        loan.setPurpose(req.getPurpose());

        loan = loanRepository.save(loan);

        if (req.getDocument1() != null && !req.getDocument1().isEmpty()) {
            try {
                documentService.uploadDocument(req.getDocument1(), userId, "AADHAR");
                log.info("Aadhar document uploaded for user ID: {}", userId);
            } catch (Exception e) {
                log.error("Failed to upload Aadhar document: {}", e.getMessage());
            }
        }
        if (req.getDocument2() != null && !req.getDocument2().isEmpty()) {
            try {
                documentService.uploadDocument(req.getDocument2(), userId, "PAN_CARD");
                log.info("PAN card document uploaded for user ID: {}", userId);
            } catch (Exception e) {
                log.error("Failed to upload PAN card document: {}", e.getMessage());
            }
        }

        List<Emi> emis = EmiCalculator.generateEmis(loan);
        emiRepository.saveAll(emis);
        loan.setEmis(emis);
        loan = loanRepository.save(loan);
        log.info("Loan applied successfully for user ID: {}, Loan ID: {}", userId, loan.getId());
        return loan;
    }

    @Override
    public Loan applyForLoan(LoanApplicationRequest request, String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (Integer.parseInt(user.getCibilScore()) < 650) {
            throw new IllegalArgumentException("CIBIL score too low for loan application");
        }

        Loan loan = Loan.builder()
                .amount(request.getAmount())
                .tenure(request.getTenure())
                .interestRate(request.getInterestRate())
                .status(LoanStatus.PENDING)
                .user(user)
                .build();

        Loan savedLoan = loanRepository.save(loan);

        List<Emi> emis = EmiCalculator.generateEmis(savedLoan);
        emiRepository.saveAll(emis);
        savedLoan.setEmis(emis);

        emailService.sendLoanApplicationEmail(user.getEmail(), user.getName(), savedLoan.getId());

        return loanRepository.save(savedLoan);
    }

    @Override
    public List<Emi> getPendingEmis() {
        log.info("Fetching pending EMIs");
        List<Emi> pendingEmis = emiRepository.findByPaidFalse();
        log.info("Found {} pending EMIs", pendingEmis.size());
        return pendingEmis;
    }

    @Override
    public List<Loan> getUserLoans(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return loanRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Override
    public Page<Loan> getAllLoans(Pageable pageable, LoanStatus status) {
        if (status != null) {
            return loanRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
        }
        return loanRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Override
    public Loan updateLoanStatus(Long loanId, LoanStatus status, String adminComments) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found"));

        loan.setStatus(status);
        loan.setAdminComments(adminComments);
        loan.setStatusUpdatedAt(LocalDateTime.now());

        Loan updatedLoan = loanRepository.save(loan);

        // Send notification to user
        User user = loan.getUser();
        emailService.sendLoanStatusUpdateEmail(
                user.getEmail(),
                user.getName(),
                loan.getId(),
                status
        );

        return updatedLoan;
    }

    @Override
    public Map<String, Object> getUserDashboard(String userId) {
        log.info("Fetching user dashboard for user ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<Loan> userLoans = loanRepository.findByUserOrderByCreatedAtDesc(user);
        List<Emi> pendingEmis = emiRepository.findByLoan_UserAndPaidFalse(user);
        List<Emi> paidEmis = emiRepository.findByLoan_UserAndPaidTrue(user);

        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("user", user);
        dashboard.put("loans", userLoans);
        dashboard.put("pendingEmis", pendingEmis);
        dashboard.put("paidEmis", paidEmis);
        dashboard.put("totalLoans", userLoans.size());
        dashboard.put("totalPendingEmis", pendingEmis.size());
        dashboard.put("totalPaidEmis", paidEmis.size());

        log.info("User dashboard retrieved for user ID: {}", userId);
        return dashboard;
    }

    @Override
    public List<Emi> getUserEmis(String userId) {
        log.info("Fetching EMIs for user ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<Emi> userEmis = emiRepository.findByLoan_UserOrderByDueDateAsc(user);
        log.info("Found {} EMIs for user ID: {}", userEmis.size(), userId);
        return userEmis;
    }

    @Override
    public List<Emi> getUserEmiHistory(String userId) {
        log.info("Fetching EMI history for user ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<Emi> paidEmis = emiRepository.findByLoan_UserAndPaidTrueOrderByDueDateDesc(user);
        log.info("Found {} paid EMIs for user ID: {}", paidEmis.size(), userId);
        return paidEmis;
    }

    @Override
    public Map<String, Object> getUserEmiStats(String userId) {
        log.info("Fetching EMI stats for user ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<Emi> allEmis = emiRepository.findByLoan_UserOrderByDueDateAsc(user);
        List<Emi> pendingEmis = emiRepository.findByLoan_UserAndPaidFalse(user);
        List<Emi> paidEmis = emiRepository.findByLoan_UserAndPaidTrue(user);

        double totalEmiAmount = allEmis.stream().mapToDouble(Emi::getAmount).sum();
        double paidEmiAmount = paidEmis.stream().mapToDouble(Emi::getAmount).sum();
        double pendingEmiAmount = pendingEmis.stream().mapToDouble(Emi::getAmount).sum();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEmis", allEmis.size());
        stats.put("paidEmis", paidEmis.size());
        stats.put("pendingEmis", pendingEmis.size());
        stats.put("totalEmiAmount", totalEmiAmount);
        stats.put("paidEmiAmount", paidEmiAmount);
        stats.put("pendingEmiAmount", pendingEmiAmount);

        log.info("EMI stats retrieved for user ID: {}", userId);
        return stats;
    }
}


