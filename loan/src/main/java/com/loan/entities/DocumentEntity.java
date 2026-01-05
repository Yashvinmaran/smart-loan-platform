package com.loan.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// DocumentEntity.java
@Entity
@Table(name = "documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String type; // AADHAR, PAN, INCOME_PROOF, etc.

    private String fileName; // Original file name

    @Column(nullable = false)
    private String url;

    private String publicId; // Cloudinary public ID

    @Builder.Default
    private String status = "PENDING"; // PENDING, APPROVED, REJECTED

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private User user;

    private LocalDateTime uploadedAt;

    // Getter for documentType (alias for type)
    public String getDocumentType() {
        return this.type;
    }

    // Setter for documentType (alias for type)
    public void setDocumentType(String documentType) {
        this.type = documentType;
    }

    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();
    }
}







