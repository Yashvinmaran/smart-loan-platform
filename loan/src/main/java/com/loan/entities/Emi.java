package com.loan.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "emis")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Emi {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double amount;
    private LocalDate dueDate;
    private Boolean paid = false;
    private LocalDateTime paidAt;

    @ManyToOne
    @JoinColumn(name = "loan_id", referencedColumnName = "id")
    @JsonIgnore
    private Loan loan;

    // Getter for status based on paid field
    public String getStatus() {
        return this.paid ? "PAID" : "PENDING";
    }

    // Setter for status (converts to paid field)
    public void setStatus(String status) {
        this.paid = "PAID".equalsIgnoreCase(status);
    }
}



