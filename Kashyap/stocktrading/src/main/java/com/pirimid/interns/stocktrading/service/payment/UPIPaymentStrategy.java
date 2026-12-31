package com.pirimid.interns.stocktrading.service.payment;

import com.pirimid.interns.stocktrading.model.User;
import com.pirimid.interns.stocktrading.model.payments.PaymentProvider;
import com.pirimid.interns.stocktrading.model.payments.UPIPayment;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class UPIPaymentStrategy implements PaymentProviderStrategy {
    @Override
    public String getType() {
        return "UPI";
    }

    @Override
    public PaymentProvider create(User user, Map<String, String> details) {
        String upiId = requireField(details, "upiId");

        if (!upiId.matches("^[a-zA-Z0-9._-]{2,30}@[a-zA-Z]{2,15}$")) {
            throw new IllegalArgumentException("Invalid UPI ID format (e.g. name@bank)");
        }

        return new UPIPayment(user, upiId);
    }
}
