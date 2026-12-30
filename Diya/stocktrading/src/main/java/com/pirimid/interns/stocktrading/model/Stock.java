package com.pirimid.interns.stocktrading.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Entity
@Getter
@Table(name = "stocks")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Stock {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID stockId;

    @NotBlank
    @Column(nullable = false, unique = true, updatable = false)
    private String stockSymbol;

    @NotBlank
    @Column(nullable = false)
    private String companyName;

    @NotBlank
    @Column(nullable = false)
    private String category;

    @NotNull
    @Positive
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal initialPrice;

    public Stock(String stockSymbol, String companyName,
                 String category, BigDecimal initialPrice) {

        this.stockSymbol = stockSymbol.trim().toUpperCase(Locale.ROOT);
        this.companyName = companyName;
        this.category = category;
        this.initialPrice = initialPrice;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Stock stock)) {
            return false;
        }

        return getStockSymbol() != null && getStockSymbol().equals(stock.getStockSymbol());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getStockSymbol());
    }
}
