package com.pirimid.interns.stocktrading.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(
        name = "holdings",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "stock_id"})
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Holding {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stock_id", nullable = false)
    @NotNull
    private Stock stock;

    @Column(nullable = false)
    private int quantity;

    @Column(
            name = "avg_buy_price",
            nullable = false,
            precision = 19,
            scale = 4
    )
    private BigDecimal averageBuyPrice;

    public Holding(User user, Stock stock, int quantity, BigDecimal averageBuyPrice) {
        this.user = user;
        this.stock = stock;
        this.quantity = quantity;
        this.averageBuyPrice = averageBuyPrice.setScale(4, RoundingMode.HALF_UP);
    }

    public void addShare(BigDecimal buyPrice, int buyQuantity) {
        int newQuantity = this.quantity + buyQuantity;
        BigDecimal totalCost = this.averageBuyPrice.multiply(BigDecimal.valueOf(this.quantity))
                .add(buyPrice.multiply(BigDecimal.valueOf(buyQuantity)));
        this.averageBuyPrice = totalCost.divide(BigDecimal.valueOf(newQuantity), 4, RoundingMode.HALF_UP);
        this.quantity = newQuantity;
    }

    public void reduceShares(int sellQuantity) {
        // Average purchase price stays the same when selling
        this.quantity -= sellQuantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Holding other)) return false;
        return getId() != null && Objects.equals(getId(), other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}