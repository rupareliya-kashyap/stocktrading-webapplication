package com.pirimid.interns.stocktrading.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Entity
@Table(
    name = "holdings",
    uniqueConstraints = @UniqueConstraint(name = "uk_holding_user_stock", columnNames = {"user_id", "stock_id"})
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Holding {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID holdingId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stock_id", nullable = false)
    private Stock stock;

    @Positive
    @Column(nullable = false)
    private int quantity;

    @NotNull
    @Positive
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal averageBuyingPrice;

    public Holding(User user, Stock stock, int quantity, BigDecimal averageBuyingPrice) {
        this.user = user;
        this.stock = stock;
        this.quantity = quantity;
        this.averageBuyingPrice = averageBuyingPrice;
    }

    public void addShares(int buyQuantity,BigDecimal buyPrice)
    {
        BigDecimal existingInvestment = averageBuyingPrice.multiply(BigDecimal.valueOf(quantity));
        BigDecimal additionalInvestment = buyPrice.multiply(BigDecimal.valueOf(buyQuantity));
        int totalQuantity = Math.addExact(quantity, buyQuantity);

        this.averageBuyingPrice = existingInvestment.add(additionalInvestment)
                .divide(BigDecimal.valueOf(totalQuantity), 2, RoundingMode.HALF_UP);

        this.quantity = totalQuantity;
    }

    public void removeShares(int sellingQuantity) {
        this.quantity -= sellingQuantity;
    }
}
