package com.pirimid.interns.stocktrading.model;

import com.pirimid.interns.stocktrading.model.payments.PaymentProvider;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "transactions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID transactionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    @NotNull
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_provider_id", nullable = false, updatable = false)
    @NotNull
    private PaymentProvider paymentProvider;

    @Column(nullable = false, precision = 19, scale = 2, updatable = false)
    @Positive
    @NotNull
    private BigDecimal amount;

    @Column(name = "transaction_time", nullable = false, updatable = false)
    private LocalDateTime transactionTime;

    public Transaction(User user, PaymentProvider paymentProvider, BigDecimal amount) {
        this.user = user;
        this.paymentProvider = paymentProvider;
        this.amount = amount;
        this.transactionTime = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Transaction other)) return false;
        return getTransactionId() != null && Objects.equals(getTransactionId(), other.getTransactionId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}