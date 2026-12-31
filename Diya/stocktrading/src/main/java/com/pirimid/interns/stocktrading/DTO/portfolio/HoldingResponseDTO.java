package com.pirimid.interns.stocktrading.DTO.portfolio;

import com.pirimid.interns.stocktrading.model.Holding;
import com.pirimid.interns.stocktrading.model.Stock;

import java.math.BigDecimal;
import java.util.UUID;

public record HoldingResponseDTO(UUID stockId, String stockSymbol, String companyName, String category,
        int quantity, BigDecimal averageBuyingPrice, BigDecimal investedAmount)
{
    public static HoldingResponseDTO from(Holding holding) {
        Stock stock = holding.getStock();
        BigDecimal investedAmount = holding.getAverageBuyingPrice().multiply(BigDecimal.valueOf(holding.getQuantity()));

        return new HoldingResponseDTO(
                stock.getStockId(),
                stock.getStockSymbol(),
                stock.getCompanyName(),
                stock.getCategory(),
                holding.getQuantity(),
                holding.getAverageBuyingPrice(),
                investedAmount
        );
    }
}