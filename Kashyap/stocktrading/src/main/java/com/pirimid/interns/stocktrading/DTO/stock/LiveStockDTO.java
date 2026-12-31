package com.pirimid.interns.stocktrading.DTO.stock;

import com.pirimid.interns.stocktrading.model.Stock;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LiveStockDTO(String stockCode, String company, BigDecimal currentPrice, LocalDateTime time) {
    public static LiveStockDTO from(Stock stock, BigDecimal currentPrice) {
        return new LiveStockDTO(
                stock.getStockCode(),
                stock.getCompany(),
                currentPrice,
                LocalDateTime.now()
        );
    }
}
