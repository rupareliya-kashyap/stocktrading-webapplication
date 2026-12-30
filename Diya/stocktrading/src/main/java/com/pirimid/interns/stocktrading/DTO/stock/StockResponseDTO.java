package com.pirimid.interns.stocktrading.DTO.stock;

import com.pirimid.interns.stocktrading.model.Stock;

import java.math.BigDecimal;
import java.util.UUID;

public record StockResponseDTO(UUID stockId, String stockSymbol, String companyName, String category, BigDecimal initialPrice)
{
    public static StockResponseDTO from(Stock stock) {
        return new StockResponseDTO(stock.getStockId(), stock.getStockSymbol(), stock.getCompanyName(),
                stock.getCategory(), stock.getInitialPrice());
    }
}