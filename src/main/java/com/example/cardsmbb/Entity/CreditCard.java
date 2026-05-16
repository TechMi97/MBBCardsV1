package com.example.cardsmbb.Entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "credit_cards")
@Data
public class CreditCard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String cardNumber;

    @Column(nullable = false)
    private String cardHolderName;

    @Column(nullable = false)
    private String cardType; // PLATINUM, GOLD, SILVER, BUSINESS

    @Column(nullable = false)
    private BigDecimal creditLimit;

    @Column(nullable = false)
    private BigDecimal currentBalance;

    @Column(nullable = false)
    private BigDecimal availableCredit;

    @Column(nullable = false)
    private Double interestRate;

    @Column(nullable = false)
    private LocalDate expiryDate;

    @Column(nullable = false)
    private String status; // ACTIVE, BLOCKED, EXPIRED, CLOSED

    private Integer creditScore;
    private String email;
    private String phoneNumber;

    @Column(nullable = false)
    private LocalDateTime issuedDate;

    private LocalDateTime lastUpdated;

    @PrePersist
    protected void onCreate() {
        issuedDate = LocalDateTime.now();
        currentBalance = BigDecimal.ZERO;
        availableCredit = creditLimit;
        status = "ACTIVE";
        generateCardNumber();
    }

    @PreUpdate
    protected void onUpdate() {
        lastUpdated = LocalDateTime.now();
        availableCredit = creditLimit.subtract(currentBalance);
    }

    private void generateCardNumber() {
        // Generate a 16-digit card number
        this.cardNumber = "4" + String.format("%015d", System.currentTimeMillis() % 1_000_000_000_000_000L);
    }
}