package com.pirimid.interns.stocktrading.model.payments;

import com.pirimid.interns.stocktrading.model.Status;
import com.pirimid.interns.stocktrading.model.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "upi_payments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UPIPayment extends PaymentProvider {
    @Column(nullable = false)
    private String customerUpiId;

    @Column(nullable = false)
    private String merchantUpiId;

    public UPIPayment(User user, String customerUpiId, String merchantUpiId) {
        this.setUser(user);
        this.customerUpiId = customerUpiId;
        this.merchantUpiId = merchantUpiId;
    }

    @Override
    public boolean pay(BigDecimal amount) { /* ... */ return true; }

    @Override
    public boolean withdraw(BigDecimal amount) { /* ... */ return true; }
}

