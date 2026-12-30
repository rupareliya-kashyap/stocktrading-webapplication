package com.pirimid.stocktradingapp.models;


import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity
public class WalletTransaction extends  BaseModel {
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stockId",nullable = false)
    private Stock stock;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userId",nullable = false)
    private User user;

    private int quantity;

    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private TransactionType type;
}
