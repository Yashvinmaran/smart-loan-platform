package com.loan.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LoginRequest {
    private String email;
    private String mobile;
    private String password;

    @Data
    static
    class DocumentSummaryDto {
        private Long id;
        private String documentType;
        private String fileName;
        private LocalDateTime uploadedAt;
        private String status;
    }
}






