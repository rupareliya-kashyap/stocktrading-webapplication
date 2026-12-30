package com.pirimid.interns.stocktrading.service.payment;

import com.pirimid.interns.stocktrading.model.User;
import com.pirimid.interns.stocktrading.model.payments.PaymentProvider;

import java.util.Map;

public interface PaymentProviderStrategy {
    String getType();

    PaymentProvider create(User user, Map<String, String> details);

    default String requireField(Map<String, String> details, String field) {
        String value = details.get(field);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing required field: " + field);
        }
        return value;
    }
}
