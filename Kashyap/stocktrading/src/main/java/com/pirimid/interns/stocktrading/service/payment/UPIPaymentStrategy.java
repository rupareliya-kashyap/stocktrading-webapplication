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
        return new UPIPayment(
                user,
                requireField(details, "upiId")
        );
    }
}
