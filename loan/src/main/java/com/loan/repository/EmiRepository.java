package com.loan.repository;

import com.loan.entities.Emi;
import com.loan.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmiRepository extends JpaRepository<Emi, Long> {
    List<Emi> findByPaidFalse();
    List<Emi> findByLoanIdAndPaidFalse(Long loanId);

    // User-specific EMI queries
    List<Emi> findByLoan_UserAndPaidFalse(User user);
    List<Emi> findByLoan_UserAndPaidTrue(User user);
    List<Emi> findByLoan_UserOrderByDueDateAsc(User user);
    List<Emi> findByLoan_UserAndPaidTrueOrderByDueDateDesc(User user);
}




