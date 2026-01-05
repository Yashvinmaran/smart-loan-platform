package com.loan.services;

import com.loan.entities.Transaction;

import java.util.List;

public interface TransactionService {
    Transaction recordTransaction(String userId, Long loanId, Double amount, String currency, String type, String remarks, String reference);
    List<Transaction> getUserTransactions(String userId);
    Double getTotalDisbursed();
    Double getTotalReceived();
}
