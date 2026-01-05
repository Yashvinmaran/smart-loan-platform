package com.loan.services.impl;

import com.loan.entities.Transaction;
import com.loan.entities.User;
import com.loan.entities.Loan;
import com.loan.repository.TransactionRepository;
import com.loan.repository.UserRepository;
import com.loan.repository.LoanRepository;
import com.loan.services.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final LoanRepository loanRepository;

    @Override
    public Transaction recordTransaction(String userId, Long loanId, Double amount, String currency, String type, String remarks, String reference) {
        User user = userRepository.findById(userId).orElse(null);
        Loan loan = loanId != null ? loanRepository.findById(loanId).orElse(null) : null;
        Transaction tx = Transaction.builder()
                .user(user)
                .loan(loan)
                .amount(amount)
                .currency(currency)
                .type(type)
                .status("SUCCESS")
                .remarks(remarks)
                .reference(reference)
                .build();
        return transactionRepository.save(tx);
    }

    @Override
    public List<Transaction> getUserTransactions(String userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return transactionRepository.findByUser(user);
    }

    @Override
    public Double getTotalDisbursed() {
        return transactionRepository.findAll()
                .stream()
                .filter(t -> "DISBURSEMENT".equalsIgnoreCase(t.getType()) && "SUCCESS".equalsIgnoreCase(t.getStatus()))
                .mapToDouble(t -> t.getAmount() == null ? 0D : t.getAmount())
                .sum();
    }

    @Override
    public Double getTotalReceived() {
        return transactionRepository.findAll()
                .stream()
                .filter(t -> "EMI_PAYMENT".equalsIgnoreCase(t.getType()) && "SUCCESS".equalsIgnoreCase(t.getStatus()))
                .mapToDouble(t -> t.getAmount() == null ? 0D : t.getAmount())
                .sum();
    }
}


