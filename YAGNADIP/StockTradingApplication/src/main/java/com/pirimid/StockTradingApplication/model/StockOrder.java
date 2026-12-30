package com.pirimid.StockTradingApplication.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
public class StockOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "stock_id",nullable = false)
    private Stock stock;

    @NotNull
    @Positive(message = "price must be Positive")
    private BigDecimal pricePerShare;

    @Column(nullable = false)
    @Positive(message = "quantity must be positive")
    private BigDecimal quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderType orderType;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
