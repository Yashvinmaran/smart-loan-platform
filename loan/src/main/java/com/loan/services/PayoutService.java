package com.loan.services;

import com.loan.entities.Loan;
import com.loan.entities.User;

public interface PayoutService {

    String disburse(User user, Loan loan, Double amount, String currency) throws Exception;
}
