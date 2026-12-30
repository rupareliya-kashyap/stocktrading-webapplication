package com.pirimid.interns.stocktrading.model.payments;

import com.pirimid.interns.stocktrading.model.Status;
import com.pirimid.interns.stocktrading.model.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Entity
@Table(name = "card_payments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CardPayment extends PaymentProvider {

    @Column(nullable = false)
    private String cardNumber;

    @Column(nullable = false)
    private String expiryMonth;

    @Column(nullable = false)
    private String expiryYear;

    @Transient
    private String cvv;

    public CardPayment(User user, String cardNumber, String expiryMonth, String expiryYear, String cvv) {
        this.setUser(user);
        this.cardNumber = cardNumber;
        this.expiryMonth = expiryMonth;
        this.expiryYear = expiryYear;
        this.cvv = cvv;
    }

    @Override
    public boolean pay(BigDecimal amount) { /* ... */ return true; }

    @Override
    public boolean withdraw(BigDecimal amount) { /* ... */ return true; }

    @Override
    public Map<String, String> getDetails() {
        return Map.of(
                "cardNumber", cardNumber,
                "expiryMonth", expiryMonth,
                "expiryYear", expiryYear
        );
    }
}

