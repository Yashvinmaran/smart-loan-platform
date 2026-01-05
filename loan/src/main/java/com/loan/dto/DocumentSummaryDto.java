package com.loan.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentSummaryDto {
    private Long id;
    private String documentType;
    private String fileName;
    private LocalDateTime uploadedAt;
    private String status;
}
