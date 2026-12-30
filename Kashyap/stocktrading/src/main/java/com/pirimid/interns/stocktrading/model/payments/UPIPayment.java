package com.pirimid.interns.stocktrading.model.payments;

import com.pirimid.interns.stocktrading.model.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Entity
@Table(name = "upi_payments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UPIPayment extends PaymentProvider {
    @Column(nullable = false)
    private String upiId;

    public UPIPayment(User user, String upiId) {
        this.setUser(user);
        this.upiId = upiId;
    }

    @Override
    public boolean pay(BigDecimal amount) { /* ... */ return true; }

    @Override
    public boolean withdraw(BigDecimal amount) { /* ... */ return true; }

    @Override
    public Map<String, String> getDetails() {
        return Map.of("upiId", upiId);
    }
}

