package com.example.cardsmbb.Controller;
import com.example.cardsmbb.Service.CardService;
import com.example.cardsmbb.Entity.CreditCard;
import com.example.cardsmbb.Entity.CardTransaction;
import com.example.cardsmbb.Service.ExternalApiService;
import com.example.cardsmbb.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/cards")
@Slf4j
public class CardController {

    @Autowired
    private CardService cardService;

    @Autowired
    private ExternalApiService externalApiService;

    // ISSUE NEW CARD
    @PostMapping("/issue")
    public ResponseEntity<ApiResponse<CreditCard>> issueCard(@Valid @RequestBody CreditCard card) {
        log.info("REQUEST: Issue New Card - {}", card.getCardHolderName());

        CreditCard issuedCard = cardService.issueNewCard(card);

        log.info("RESPONSE: Card issued - {}", issuedCard.getCardNumber());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Card issued successfully", issuedCard));
    }

    // MAKE PURCHASE
    @PostMapping("/purchase")
    public ResponseEntity<ApiResponse<CardTransaction>> makePurchase(
            @RequestParam String cardNumber,
            @RequestParam BigDecimal amount,
            @RequestParam String merchantName,
            @RequestParam String merchantCategory,
            @RequestParam String description) {
        log.info("REQUEST: Purchase - Card: {}, Amount: {}, Merchant: {}", cardNumber, amount, merchantName);

        CardTransaction transaction = cardService.makePurchase(cardNumber, amount,
                merchantName, merchantCategory, description);

        log.info("RESPONSE: Purchase successful - Transaction ID: {}", transaction.getTransactionId());
        return ResponseEntity.ok(new ApiResponse<>(true, "Purchase successful", transaction));
    }

    // MAKE PAYMENT
    @PostMapping("/payment")
    public ResponseEntity<ApiResponse<CardTransaction>> makePayment(
            @RequestParam String cardNumber,
            @RequestParam BigDecimal amount,
            @RequestParam String description) {
        log.info("REQUEST: Payment - Card: {}, Amount: {}", cardNumber, amount);

        CardTransaction transaction = cardService.makePayment(cardNumber, amount, description);

        log.info("RESPONSE: Payment successful - Transaction ID: {}", transaction.getTransactionId());
        return ResponseEntity.ok(new ApiResponse<>(true, "Payment successful", transaction));
    }

    // GET CARD DETAILS
    @GetMapping("/{cardNumber}")
    public ResponseEntity<ApiResponse<CreditCard>> getCardDetails(@PathVariable String cardNumber) {
        log.info("REQUEST: Get Card Details - {}", cardNumber);

        CreditCard card = cardService.getCardDetails(cardNumber);

        log.info("RESPONSE: Card details retrieved - {}", card.getCardNumber());
        return ResponseEntity.ok(new ApiResponse<>(true, "Card details retrieved", card));
    }

    // GET TRANSACTIONS WITH PAGINATION (10 per page)
    @GetMapping("/{cardNumber}/transactions")
    public ResponseEntity<ApiResponse<Page<CardTransaction>>> getTransactions(
            @PathVariable String cardNumber,
            @RequestParam(defaultValue = "0") int page) {
        log.info("REQUEST: Get Transactions - Card: {}, Page: {}", cardNumber, page);

        Page<CardTransaction> transactions = cardService.getTransactionHistory(cardNumber, page);

        log.info("RESPONSE: Retrieved {} transactions", transactions.getNumberOfElements());
        return ResponseEntity.ok(new ApiResponse<>(true, "Transactions retrieved", transactions));
    }

    // BLOCK CARD
    @PutMapping("/{cardNumber}/block")
    public ResponseEntity<ApiResponse<CreditCard>> blockCard(
            @PathVariable String cardNumber,
            @RequestParam String reason) {
        log.info("REQUEST: Block Card - {}, Reason: {}", cardNumber, reason);

        CreditCard card = cardService.blockCard(cardNumber, reason);

        log.info("RESPONSE: Card blocked - {}", card.getCardNumber());
        return ResponseEntity.ok(new ApiResponse<>(true, "Card blocked successfully", card));
    }


    @PutMapping("/{cardNumber}/unblock")
    public ResponseEntity<ApiResponse<CreditCard>> unblockCard(
            @PathVariable String cardNumber,
            @RequestParam String reason) {
        log.info("REQUEST: Unblock Card - {}, Reason: {}", cardNumber, reason);

        CreditCard card = cardService.unblockCard(cardNumber, reason);

        log.info("RESPONSE: Card unblocked - {}", card.getCardNumber());
        return ResponseEntity.ok(new ApiResponse<>(true, "Card unblocked successfully", card));
    }


    @GetMapping("/{cardNumber}/monthly-spending")
    public ResponseEntity<ApiResponse<BigDecimal>> getMonthlySpending(@PathVariable String cardNumber) {
        log.info("REQUEST: Get monthly spending for card: {}", cardNumber);

        BigDecimal spending = cardService.getCurrentMonthSpending(cardNumber);

        log.info("RESPONSE: Monthly spending: {}", spending);
        return ResponseEntity.ok(new ApiResponse<>(true, "Monthly spending retrieved", spending));
    }

    @GetMapping("/{cardNumber}/spending-categories")
    public ResponseEntity<ApiResponse<List<Object[]>>> getSpendingByCategory(@PathVariable String cardNumber) {
        log.info("REQUEST: Get spending by category for card: {}", cardNumber);

        List<Object[]> spendingByCategory = cardService.getSpendingByCategory(cardNumber);

        log.info("RESPONSE: Retrieved spending for {} categories", spendingByCategory.size());
        return ResponseEntity.ok(new ApiResponse<>(true, "Spending by category retrieved", spendingByCategory));
    }

    @GetMapping("/exchange-rates/{baseCurrency}")
    public ResponseEntity<ApiResponse<Object>> getExchangeRates(@PathVariable String baseCurrency) {
        log.info("REQUEST: Get exchange rates from REAL API - {}", baseCurrency);

        Object exchangeRates = externalApiService.getExchangeRates(baseCurrency);

        return ResponseEntity.ok(new ApiResponse<>(true, "Exchange rates retrieved from third party API", exchangeRates));
    }
}