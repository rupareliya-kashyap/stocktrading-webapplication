package com.pirimid.interns.stocktrading.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "stocks")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Stock {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID stockId;

    @Column(nullable = false, unique = true, updatable = false)
    @NotNull
    private String stockCode;

    @Column(nullable = false, unique = true)
    private String company;

    @Column(nullable = false)
    private String category;

    public Stock(String stockCode, String company, String category) {
        this.stockCode = stockCode.toUpperCase(Locale.ROOT);
        this.company = company;
        this.category = category;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Stock other)) return false;

        return getStockCode() != null && Objects.equals(getStockCode(), other.getStockCode());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getStockCode());
    }
}


