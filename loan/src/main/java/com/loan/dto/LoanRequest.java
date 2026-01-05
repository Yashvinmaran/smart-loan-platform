package com.loan.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class LoanRequest {
    private double amount;
    private int tenure;
    private String purpose;
    private MultipartFile document1;
    private MultipartFile document2;
}




