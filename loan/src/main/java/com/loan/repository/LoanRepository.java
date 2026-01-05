package com.loan.repository;

import com.loan.entities.Loan;
import com.loan.entities.User;
import com.loan.enums.LoanStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    @Query("SELECT l FROM Loan l LEFT JOIN FETCH l.user WHERE l.status = :status ORDER BY l.createdAt DESC")
    Page<Loan> findByStatusOrderByCreatedAtDesc(LoanStatus status, Pageable pageable);
    @Query("SELECT l FROM Loan l LEFT JOIN FETCH l.user ORDER BY l.createdAt DESC")
    Page<Loan> findAllByOrderByCreatedAtDesc(Pageable pageable);
    List<Loan> findByUserOrderByCreatedAtDesc(User user);

    // Custom methods for dashboard statistics
    long countByStatus(LoanStatus status);

    @Query("SELECT COALESCE(SUM(l.amount), 0) FROM Loan l")
    double sumAllLoanAmounts();
}




