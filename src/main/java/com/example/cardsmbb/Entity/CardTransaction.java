package com.example.cardsmbb.Entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "card_transactions")
@Data
public class CardTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String transactionId;

    @Column(nullable = false)
    private String cardNumber;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private String transactionType; // PURCHASE, PAYMENT, CASH_ADVANCE, REFUND, FEE

    private String merchantName;
    private String merchantCategory; // GROCERY, DINING, TRAVEL, etc.
    private String description;

    @Column(nullable = false)
    private LocalDateTime transactionDate;

    @Column(nullable = false)
    private String status; // SUCCESS, FAILED, PENDING, DECLINED

    private String declineReason;

    @PrePersist
    protected void onCreate() {
        transactionDate = LocalDateTime.now();
        transactionId = "TXN" + System.currentTimeMillis() + String.format("%04d", (int)(Math.random() * 10000));
    }
}