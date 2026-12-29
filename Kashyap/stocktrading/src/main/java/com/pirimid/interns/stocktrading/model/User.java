package com.pirimid.interns.stocktrading.model;

import com.pirimid.interns.stocktrading.model.payments.PaymentProvider;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MapKey;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {
    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID userId;

    @Getter
    @Column(nullable = false, unique = true)
    @NotNull
    private String username;

    @Column(nullable = false)
    @NotNull
    private String password;

    @Setter
    @Getter
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal funds;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @MapKey(name = "stock")
    private Map<@NotNull Stock, @NotNull @Valid Holding> holdings = new HashMap<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Order> orders = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PaymentProvider> paymentProviders = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Transaction> transactions = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.ACTIVE;

    public User(String username, String password) {
        this.username = Objects.requireNonNull(username, "username must not be null");
        this.password = Objects.requireNonNull(password, "password must not be null");
        this.funds = BigDecimal.ZERO;
    }

    public Map<Stock, Holding> getAllHoldings() {
        return Map.copyOf(holdings);
    }

    public Holding getHolding(Stock stock) {
        return holdings.get(stock);
    }

    public void addHolding(Stock stock, Holding entry) {
        holdings.put(stock, entry);
    }

    public void removeHolding(Stock stock) {
        Holding removed = holdings.remove(stock);
        if (removed != null) {
            removed.setUser(null);
        }
    }

    public List<Order> getOrders() {
        return List.copyOf(orders);
    }

    public void addOrder(Order order) {
        orders.add(order);
    }

    public List<PaymentProvider> getPaymentProviders() {
        return List.copyOf(paymentProviders);
    }

    public void addPaymentProvider(PaymentProvider provider) {
        paymentProviders.add(provider);
    }

    public void removePaymentProvider(PaymentProvider provider) {
        provider.setStatus(Status.CLOSED);
    }

    public List<Transaction> getTransactions() {
        return List.copyOf(transactions);
    }

    public void addTransaction(@Valid Transaction transaction) {
        transactions.add(transaction);
    }

    public void deleteUser() {
        status = Status.CLOSED;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", funds=" + funds +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User other)) return false;
        return getUserId() != null && Objects.equals(getUserId(), other.getUserId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

