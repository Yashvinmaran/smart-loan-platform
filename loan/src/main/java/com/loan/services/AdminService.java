package com.loan.services;

import com.loan.dto.DocumentSummaryDto;
import com.loan.dto.EmiSummaryDto;
import com.loan.dto.LoanSummaryDto;
import com.loan.dto.UserDetailsDto;
import com.loan.entities.DocumentEntity;
import com.loan.entities.Emi;
import com.loan.entities.Loan;
import com.loan.entities.Transaction;
import com.loan.entities.User;
import com.loan.enums.LoanStatus;
import com.loan.repository.DocumentRepository;
import com.loan.repository.LoanRepository;
import com.loan.repository.TransactionRepository;
import com.loan.repository.UserRepository;
import com.loan.services.impl.SimulatedPayoutService;
import com.loan.util.EmiCalculator;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// AdminService.java
@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {
    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final DocumentRepository documentRepository;
    private final TransactionRepository transactionRepository;
    private final SimulatedPayoutService payoutService;
    private final NotificationService notificationService;

    @Transactional
    public Loan updateLoanStatus(Long loanId, LoanStatus status, String adminComments) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found"));

        loan.setStatus(status);
        loan.setAdminComments(adminComments);
        loan.setStatusUpdatedAt(LocalDateTime.now());

        Loan updatedLoan = loanRepository.save(loan);

        // Send notification to user
        User user = loan.getUser();
        emailService.sendLoanStatusUpdateEmail(user.getEmail(), user.getName(), loan.getId(), status);

        if (status == LoanStatus.APPROVED) {
            // Disburse and record transaction via PayoutService
            try {
                // record a pending transaction first (optional)
                Transaction pending = Transaction.builder()
                        .user(user)
                        .loan(loan)
                        .amount(loan.getAmount())
                        .currency("INR")
                        .type("DISBURSEMENT")
                        .status("PENDING")
                        .remarks("Disbursement started by admin")
                        .build();
                // save using transactionRepository or TransactionService
                pending = transactionRepository.save(pending);

                // perform payout via injected PayoutService
                String payoutRef = payoutService.disburse(user, loan, loan.getAmount(), "INR");

                // mark as success
                pending.setStatus("SUCCESS");
                pending.setReference(payoutRef);
                pending.setProcessedAt(LocalDateTime.now());
                transactionRepository.save(pending);

                // create notification to user
                notificationService.createNotification(user.getId(), "Loan Disbursed",
                        "Your loan of ₹" + loan.getAmount() + " has been disbursed. Reference: " + payoutRef);

                // Generate EMIs for the loan
                List<Emi> emis = EmiCalculator.generateEmis(loan);
                loan.setEmis(emis);
                loanRepository.save(loan);

            } catch (Exception e) {
                log.error("Disbursement failed: {}", e.getMessage());
                notificationService.createNotification(user.getId(), "Disbursement Failed",
                        "Disbursement for your loan #" + loan.getId() + " failed. Admin will retry.");
                // Optionally set loan status or leave as APPROVED
            }
        }

        return updatedLoan;
    }


    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public User updateUserCibilScore(String userId, String newCibilScore) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setCibilScore(newCibilScore);
        return userRepository.save(user);
    }

    public Page<Loan> getAllLoans(Pageable pageable, LoanStatus status) {
        Page<Loan> loans;
        if (status != null) {
            loans = loanRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
        } else {
            loans = loanRepository.findAllByOrderByCreatedAtDesc(pageable);
        }

        // Ensure user data is loaded for each loan
        loans.forEach(loan -> {
            if (loan.getUser() != null) {
                // User data is already loaded via JPA relationship
                // This ensures all user fields are available in the response
            }
        });

        return loans;
    }

    public void deleteUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Delete associated documents first
        List<DocumentEntity> documents = documentRepository.findByUser(user);
        documentRepository.deleteAll(documents);

        // Delete associated loans and their EMIs
        List<Loan> loans = loanRepository.findByUserOrderByCreatedAtDesc(user);
        for (Loan loan : loans) {
            // Delete associated EMIs
            // Assuming EMIs are deleted via cascade or separate logic
        }
        loanRepository.deleteAll(loans);

        // Finally delete the user
        userRepository.delete(user);
    }

    public List<DocumentEntity> getUserDocuments(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return documentRepository.findByUser(user);
    }

    private void disburseLoanAmount(Loan loan) {
        // Implement loan disbursement logic
        log.info("Disbursing loan amount: {} to user: {}",
                loan.getAmount(), loan.getUser().getEmail());
        // Integration with payment gateway would happen here
    }

    // Dashboard statistics methods
    public long getTotalUsers() {
        return userRepository.count();
    }

    public long getTotalLoans() {
        return loanRepository.count();
    }

    public long getLoansByStatus(LoanStatus status) {
        return loanRepository.countByStatus(status);
    }

    public double getTotalLoanAmount() {
        return loanRepository.sumAllLoanAmounts();
    }

    public double getTotalDisbursedAmount() {
        return transactionRepository.sumDisbursedAmounts();
    }

    public double getTotalReceivedAmount() {
        return transactionRepository.sumReceivedAmounts();
    }

    public UserDetailsDto getUserDetails(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        UserDetailsDto dto = new UserDetailsDto();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setMobile(user.getMobile());
        dto.setCibilScore(user.getCibilScore());
        dto.setPan(user.getPan());
        dto.setAadhar(user.getAadhar());
        dto.setRole(user.getRole().toString());
        dto.setActive(user.getActive());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());

        // Get user's loans
        List<Loan> loans = loanRepository.findByUserOrderByCreatedAtDesc(user);
        dto.setTotalLoans(loans.size());

        int approvedLoans = 0, pendingLoans = 0, rejectedLoans = 0;
        double totalLoanAmount = 0, approvedLoanAmount = 0;

        List<LoanSummaryDto> loanSummaries = new ArrayList<>();
        for (Loan loan : loans) {
            totalLoanAmount += loan.getAmount();

            switch (loan.getStatus()) {
                case APPROVED:
                    approvedLoans++;
                    approvedLoanAmount += loan.getAmount();
                    break;
                case PENDING:
                    pendingLoans++;
                    break;
                case REJECTED:
                    rejectedLoans++;
                    break;
            }

            LoanSummaryDto loanDto = new LoanSummaryDto();
            loanDto.setId(loan.getId());
            loanDto.setAmount(loan.getAmount());
            loanDto.setTenure(loan.getTenure());
            loanDto.setInterestRate(loan.getInterestRate());
            loanDto.setPurpose(loan.getPurpose());
            loanDto.setStatus(loan.getStatus().toString());
            loanDto.setCreatedAt(loan.getCreatedAt());

            // Count EMIs for this loan
            int totalEmis = loan.getEmis().size();
            int paidEmis = (int) loan.getEmis().stream().filter(Emi::getPaid).count();
            int pendingEmis = totalEmis - paidEmis;

            loanDto.setTotalEmis(totalEmis);
            loanDto.setPaidEmis(paidEmis);
            loanDto.setPendingEmis(pendingEmis);

            loanSummaries.add(loanDto);
        }

        dto.setApprovedLoans(approvedLoans);
        dto.setPendingLoans(pendingLoans);
        dto.setRejectedLoans(rejectedLoans);
        dto.setTotalLoanAmount(totalLoanAmount);
        dto.setApprovedLoanAmount(approvedLoanAmount);
        dto.setLoans(loanSummaries);

        // Get user's EMIs
        List<Emi> allEmis = new ArrayList<>();
        for (Loan loan : loans) {
            allEmis.addAll(loan.getEmis());
        }

        dto.setTotalEmis(allEmis.size());
        int paidEmis = (int) allEmis.stream().filter(Emi::getPaid).count();
        int pendingEmis = allEmis.size() - paidEmis;

        dto.setPaidEmis(paidEmis);
        dto.setPendingEmis(pendingEmis);

        double totalEmiAmount = allEmis.stream().mapToDouble(Emi::getAmount).sum();
        double paidEmiAmount = allEmis.stream().filter(Emi::getPaid).mapToDouble(Emi::getAmount).sum();
        double pendingEmiAmount = totalEmiAmount - paidEmiAmount;

        dto.setTotalEmiAmount(totalEmiAmount);
        dto.setPaidEmiAmount(paidEmiAmount);
        dto.setPendingEmiAmount(pendingEmiAmount);

        // Convert EMIs to DTOs
        List<EmiSummaryDto> emiSummaries = new ArrayList<>();
        for (Emi emi : allEmis) {
            EmiSummaryDto emiDto = new EmiSummaryDto();
            emiDto.setId(emi.getId());
            emiDto.setAmount(emi.getAmount());
            emiDto.setDueDate(emi.getDueDate());
            emiDto.setStatus(emi.getPaid() ? "PAID" : "PENDING");
            emiDto.setLoanId(emi.getLoan().getId());
            emiDto.setLoanPurpose(emi.getLoan().getPurpose());
            emiSummaries.add(emiDto);
        }
        dto.setEmis(emiSummaries);

        // Get user's documents
        List<DocumentEntity> documents = documentRepository.findByUser(user);
        dto.setTotalDocuments(documents.size());

        List<DocumentSummaryDto> documentSummaries = new ArrayList<>();
        for (DocumentEntity doc : documents) {
            DocumentSummaryDto docDto = new DocumentSummaryDto();
            docDto.setId(doc.getId());
            docDto.setDocumentType(doc.getDocumentType());
            docDto.setFileName(doc.getFileName());
            docDto.setUploadedAt(doc.getUploadedAt());
            docDto.setStatus(doc.getStatus());
            documentSummaries.add(docDto);
        }
        dto.setDocuments(documentSummaries);

        return dto;
    }

    @Transactional
    public void payEmi(String loanId, Double amount) {
        Long loanIdLong;
        try {
            loanIdLong = Long.parseLong(loanId);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid loan ID format");
        }
        Loan loan = loanRepository.findById(loanIdLong)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found"));

        // Find the next pending EMI for this loan
        Emi pendingEmi = loan.getEmis().stream()
                .filter(emi -> !emi.getPaid())
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No pending EMI found for this loan"));

        // Mark EMI as paid
        pendingEmi.setPaid(true);
        pendingEmi.setPaidAt(LocalDateTime.now());

        // Create transaction record
        Transaction transaction = Transaction.builder()
                .user(loan.getUser())
                .loan(loan)
                .amount(amount)
                .currency("INR")
                .type("EMI_PAYMENT")
                .status("SUCCESS")
                .remarks("EMI payment processed by admin")
                .processedAt(LocalDateTime.now())
                .build();

        transactionRepository.save(transaction);

        // Create notification
        notificationService.createNotification(loan.getUser().getId(), "EMI Payment Successful",
                "Your EMI of ₹" + amount + " for loan #" + loan.getId() + " has been paid successfully.");
    }
}



