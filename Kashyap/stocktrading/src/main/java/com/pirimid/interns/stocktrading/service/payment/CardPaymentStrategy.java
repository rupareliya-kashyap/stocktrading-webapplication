package com.pirimid.interns.stocktrading.service.payment;

import com.pirimid.interns.stocktrading.model.User;
import com.pirimid.interns.stocktrading.model.payments.CardPayment;
import com.pirimid.interns.stocktrading.model.payments.PaymentProvider;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.util.Map;

@Component
public class CardPaymentStrategy implements PaymentProviderStrategy {
    @Override
    public String getType() {
        return "CARD";
    }

    @Override
    public PaymentProvider create(User user, Map<String, String> details) {
        String cardNumber = requireField(details, "cardNumber");
        if (!cardNumber.matches("\\d{16}")) {
            throw new IllegalArgumentException("Card number must be exactly 16 digits (0-9)");
        }

        String expiryMonth = requireField(details, "expiryMonth");
        int month;
        try {
            month = Integer.parseInt(expiryMonth);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Expiry month must be a number between 01 and 12");
        }
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Expiry month must be between 01 and 12");
        }

        String expiryYear = requireField(details, "expiryYear");
        if (!expiryYear.matches("\\d{4}")) {
            throw new IllegalArgumentException("Expiry year must be a 4-digit year (e.g. 2028)");
        }
        int year = Integer.parseInt(expiryYear);

        YearMonth expiry = YearMonth.of(year, month);
        if (expiry.isBefore(YearMonth.now())) {
            throw new IllegalArgumentException("Card expiry date must not be in the past");
        }

        String cvv = requireField(details, "cvv");
        if (!cvv.matches("\\d{3,4}")) {
            throw new IllegalArgumentException("CVV must be 3 or 4 digits (0-9)");
        }

        return new CardPayment(user, cardNumber, expiryMonth, expiryYear, cvv);
    }
}
