package com.loan.repository;

import com.loan.entities.Transaction;
import com.loan.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUser(User user);

    // Custom methods for dashboard statistics
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.type = 'DISBURSEMENT' AND t.status = 'SUCCESS'")
    double sumDisbursedAmounts();

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.type = 'PAYMENT' AND t.status = 'SUCCESS'")
    double sumReceivedAmounts();
}
