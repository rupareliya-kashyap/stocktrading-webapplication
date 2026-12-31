package com.pirimid.StockTradingApplication.model;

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
import jakarta.validation.constraints.Positive;
import lombok.Data;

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
