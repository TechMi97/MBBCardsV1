package com.example.cardsmbb.Repository;

import com.example.cardsmbb.Entity.CreditCard;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CreditCardRepository extends JpaRepository<CreditCard, Long> {

    // Find by card number (most common operation)
    Optional<CreditCard> findByCardNumber(String cardNumber);

    // Find cards by status (ACTIVE, BLOCKED, EXPIRED, CLOSED)
    List<CreditCard> findByStatus(String status);

    // Count cards by status
    @Query("SELECT COUNT(c) FROM CreditCard c WHERE c.status = :status")
    long countByStatus(@Param("status") String status);
}
