package com.loan.util;

import com.loan.entities.Emi;
import com.loan.entities.Loan;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmiCalculator {
    public static List<Emi> generateEmis(Loan loan) {
        List<Emi> emis = new ArrayList<>();
        double monthlyRate = loan.getInterestRate() / 12 / 100;
        double emiAmount = (loan.getAmount() * monthlyRate * Math.pow(1+monthlyRate, loan.getTenure()))
                / (Math.pow(1+monthlyRate, loan.getTenure()) - 1);

        for (int i = 1; i <= loan.getTenure(); i++) {
            Emi emi = new Emi(null, emiAmount, LocalDate.now().plusMonths(i), false, null, loan);
            emis.add(emi);
        }
        return emis;
    }
}



