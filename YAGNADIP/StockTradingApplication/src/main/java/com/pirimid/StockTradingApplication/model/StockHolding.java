package com.pirimid.StockTradingApplication.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(
        name = "stockHoldings",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"user_id", "stock_id"}
                )
        }
)
@Data
public class StockHolding {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="stock_id")
    private Stock stock;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="user_id")
    private User user;

    @Positive(message = "quantity must be positive")
    @Column(nullable = false, precision = 14, scale = 4)
    private BigDecimal quantity;

    @Positive(message = "Average price must be positive")
    @Column(nullable = false, precision = 16, scale = 6)
    private BigDecimal averagePrice;
}
