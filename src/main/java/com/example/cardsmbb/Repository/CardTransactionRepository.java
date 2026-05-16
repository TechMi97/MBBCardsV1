package com.example.cardsmbb.Repository;

import com.example.cardsmbb.Entity.CardTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CardTransactionRepository extends JpaRepository<CardTransaction, Long> {

    // Find transactions by card number with pagination (most common for history)
    Page<CardTransaction> findByCardNumberOrderByTransactionDateDesc(String cardNumber, Pageable pageable);

    // Custom query to get total spending by card in current month
    @Query("SELECT SUM(t.amount) FROM CardTransaction t WHERE t.cardNumber = :cardNumber " +
            "AND t.transactionType = 'PURCHASE' AND t.status = 'SUCCESS' " +
            "AND MONTH(t.transactionDate) = MONTH(CURRENT_DATE) " +
            "AND YEAR(t.transactionDate) = YEAR(CURRENT_DATE)")
    BigDecimal getCurrentMonthSpending(@Param("cardNumber") String cardNumber);

    // Custom query to get total spending by merchant category
    @Query("SELECT t.merchantCategory, SUM(t.amount) FROM CardTransaction t " +
            "WHERE t.cardNumber = :cardNumber AND t.status = 'SUCCESS' " +
            "GROUP BY t.merchantCategory")
    List<Object[]> getSpendingByMerchantCategory(@Param("cardNumber") String cardNumber);
}