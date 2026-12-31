package com.pirimid.interns.stocktrading.model;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.*;

@Entity
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Getter
    private UUID userId;

    @Getter
    @Column(nullable = false, unique = true)
    @NotNull
    private String username;

    @NotNull
    @Column(nullable = false)
    private String password;

    @Getter
    @Setter
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal availableFunds;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @MapKey(name = "stock")
    private Map<@NotNull Stock, @NotNull @Valid Holding> holdings = new HashMap<>();

    public User(String username,String password)
    {
        this.username = Objects.requireNonNull(username,"Enter valid username");
        this.password = Objects.requireNonNull(password,"Enter valid password");
        this.availableFunds = BigDecimal.ZERO;
    }

    public Map<Stock, Holding> getAllHoldings() {
        return Map.copyOf(holdings);
    }

    public Holding getHolding(Stock stock) {
        return holdings.get(stock);
    }

    public void addHolding(Stock stock, int quantity, BigDecimal buyingPrice) {

        Holding holding = holdings.get(stock);

        if (holding == null) {
            holding = new Holding(this, stock, quantity, buyingPrice);
            holdings.put(stock, holding);
        } else {
            holding.addShares(quantity, buyingPrice);
        }
    }

    public void removeHolding(Stock stock, int quantity) {
        Holding holding = holdings.get(stock);

        if (holding.getQuantity() == quantity) {
            holdings.remove(stock);
        } else {
            holding.removeShares(quantity);
        }
    }
}