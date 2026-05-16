package com.example.cardsmbb.Service;

import com.example.cardsmbb.Entity.CreditCard;
import com.example.cardsmbb.Entity.CardTransaction;
import com.example.cardsmbb.Repository.CreditCardRepository;
import com.example.cardsmbb.Repository.CardTransactionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
@Transactional
public class CardService {

    @Autowired
    private CreditCardRepository creditCardRepository;

    @Autowired
    private CardTransactionRepository cardTransactionRepository;

    @Transactional(readOnly = true)
    public List<CreditCard> getCardsByStatus(String status) {
        log.info("Fetching all cards with status: {}", status);
        return creditCardRepository.findByStatus(status);
    }

    @Transactional(readOnly = true)
    public BigDecimal getCurrentMonthSpending(String cardNumber) {
        log.info("Calculating current month spending for card: {}", cardNumber);
        BigDecimal spending = cardTransactionRepository.getCurrentMonthSpending(cardNumber);
        return spending != null ? spending : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public List<Object[]> getSpendingByCategory(String cardNumber) {
        log.info("Getting spending breakdown by category for card: {}", cardNumber);
        return cardTransactionRepository.getSpendingByMerchantCategory(cardNumber);
    }

    // CREATE NEW CARD - with Transactional
    @Transactional
    public CreditCard issueNewCard(CreditCard card) {
        log.info("Issuing new credit card for: {}", card.getCardHolderName());

        // Validate credit score
        if (card.getCreditScore() != null && card.getCreditScore() < 650) {
            throw new RuntimeException("Credit score too low for credit card issuance");
        }

        // Set default values based on card type
        setCardDefaultsBasedOnType(card);

        // Set expiry date (5 years from now)
        card.setExpiryDate(LocalDate.now().plusYears(5));

        CreditCard savedCard = creditCardRepository.save(card);
        log.info("Card issued successfully with number: {}", savedCard.getCardNumber());

        return savedCard;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveDeclinedTransaction(CardTransaction transaction) {
        cardTransactionRepository.save(transaction);
        log.info("Declined transaction saved: {}", transaction.getTransactionId());
    }
    // MAKE PURCHASE - with Transactional
    @Transactional
    public CardTransaction makePurchase(String cardNumber, BigDecimal amount, String merchantName,
                                        String merchantCategory, String description) {
        log.info("Processing purchase of {} on card: {} at {}", amount, cardNumber, merchantName);

        CreditCard card = creditCardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new RuntimeException("Card not found"));

        // Validate card status
        if (!"ACTIVE".equals(card.getStatus())) {
            throw new RuntimeException("Card is not active. Status: " + card.getStatus());
        }

        // Check expiry
        if (card.getExpiryDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("Card has expired");
        }

        // Check available credit
        if (card.getAvailableCredit().compareTo(amount) < 0) {
            CardTransaction declinedTransaction = createTransaction(card, amount, merchantName,
                    merchantCategory, description, "DECLINED", "Insufficient credit limit");
            saveDeclinedTransaction(declinedTransaction);
            throw new RuntimeException("Insufficient credit limit");
        }

        // Process transaction
        card.setCurrentBalance(card.getCurrentBalance().add(amount));
        card.setAvailableCredit(card.getAvailableCredit().subtract(amount));
        creditCardRepository.save(card);

        CardTransaction transaction = createTransaction(card, amount, merchantName,
                merchantCategory, description, "SUCCESS", null);

        CardTransaction savedTransaction = cardTransactionRepository.save(transaction);
        log.info("Purchase successful. New balance: {}, Available credit: {}",
                card.getCurrentBalance(), card.getAvailableCredit());

        return savedTransaction;
    }
    @Transactional
    public CardTransaction makePayment(String cardNumber, BigDecimal amount, String description) {
        log.info("Processing payment of {} on card: {}", amount, cardNumber);

        CreditCard card = creditCardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new RuntimeException("Card not found"));

        if (amount.compareTo(card.getCurrentBalance()) > 0) {
            throw new RuntimeException("Payment amount exceeds current balance");
        }

        card.setCurrentBalance(card.getCurrentBalance().subtract(amount));
        card.setAvailableCredit(card.getAvailableCredit().add(amount));
        creditCardRepository.save(card);

        CardTransaction transaction = createTransaction(card, amount, "PAYMENT",
                "BANK", description, "SUCCESS", null);
        transaction.setTransactionType("PAYMENT");

        CardTransaction savedTransaction = cardTransactionRepository.save(transaction);
        log.info("Payment successful. New balance: {}", card.getCurrentBalance());

        return savedTransaction;
    }

    // GET CARD DETAILS - with Transactional(readOnly = true)
    @Transactional(readOnly = true)
    public CreditCard getCardDetails(String cardNumber) {
        log.info("Fetching card details for: {}", cardNumber);
        return creditCardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new RuntimeException("Card not found"));
    }

    // GET TRANSACTION HISTORY WITH PAGINATION (10 records per page)
    @Transactional(readOnly = true)
    public Page<CardTransaction> getTransactionHistory(String cardNumber, int page) {
        log.info("Fetching transaction history for card: {}, page: {}", cardNumber, page);

        Pageable pageable = PageRequest.of(page, 10);
        return cardTransactionRepository.findByCardNumberOrderByTransactionDateDesc(cardNumber, pageable);
    }

    // BLOCK CARD - with Transactional
    @Transactional
    public CreditCard blockCard(String cardNumber, String reason) {
        log.info("Blocking card: {} due to: {}", cardNumber, reason);

        CreditCard card = creditCardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new RuntimeException("Card not found"));

        card.setStatus("BLOCKED");
        CreditCard updatedCard = creditCardRepository.save(card);
        log.info("Card blocked successfully");

        return updatedCard;
    }

    @Transactional
    public CreditCard unblockCard(String cardNumber, String reason) {
        log.info("Unblocking card: {} due to: {}", cardNumber, reason);

        CreditCard card = creditCardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new RuntimeException("Card not found"));

        if (!"BLOCKED".equals(card.getStatus())) {
            throw new RuntimeException("Card is not blocked. Current status: " + card.getStatus());
        }

        card.setStatus("ACTIVE");
        CreditCard updatedCard = creditCardRepository.save(card);
        log.info("Card unblocked successfully: {}", card.getCardNumber());

        return updatedCard;
    }

    private void setCardDefaultsBasedOnType(CreditCard card) {
        switch (card.getCardType().toUpperCase()) {
            case "PLATINUM":
                card.setCreditLimit(BigDecimal.valueOf(50000));
                card.setInterestRate(15.99);
                break;
            case "GOLD":
                card.setCreditLimit(BigDecimal.valueOf(25000));
                card.setInterestRate(18.99);
                break;
            case "BUSINESS":
                card.setCreditLimit(BigDecimal.valueOf(100000));
                card.setInterestRate(14.99);
                break;
            default: // SILVER
                card.setCreditLimit(BigDecimal.valueOf(10000));
                card.setInterestRate(21.99);
        }
    }

    private CardTransaction createTransaction(CreditCard card, BigDecimal amount, String merchantName,
                                              String merchantCategory, String description,
                                              String status, String declineReason) {
        CardTransaction transaction = new CardTransaction();
        transaction.setCardNumber(card.getCardNumber());
        transaction.setAmount(amount);
        transaction.setTransactionType("PURCHASE");
        transaction.setMerchantName(merchantName);
        transaction.setMerchantCategory(merchantCategory);
        transaction.setDescription(description);
        transaction.setStatus(status);
        transaction.setDeclineReason(declineReason);
        return transaction;
    }

}