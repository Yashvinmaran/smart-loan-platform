package com.loan.services.impl;

import com.loan.entities.Loan;
import com.loan.entities.User;
import com.loan.services.PayoutService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class SimulatedPayoutService implements PayoutService {
    @Override
    public String disburse(User user, Loan loan, Double amount, String currency) {
        // Simulate payout (for production replace with real payout API like Razorpay Payouts)
        log.info("Simulating disbursement to user {} amount {}", user.getEmail(), amount);
        // simulate success
        return "SIM-" + UUID.randomUUID().toString();
    }
}
