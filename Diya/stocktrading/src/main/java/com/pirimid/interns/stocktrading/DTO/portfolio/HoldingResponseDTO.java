package com.pirimid.interns.stocktrading.DTO.portfolio;

import com.pirimid.interns.stocktrading.model.Holding;
import com.pirimid.interns.stocktrading.model.Stock;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

public record HoldingResponseDTO(
        UUID stockId,
        String stockSymbol,
        String companyName,
        String category,
        int quantity,
        BigDecimal averageBuyingPrice,
        BigDecimal currentPrice,
        BigDecimal investedAmount,
        BigDecimal currentValue,
        BigDecimal profitLoss,
        BigDecimal profitLossPercentage
)
{
    public static HoldingResponseDTO from(Holding holding, BigDecimal currentPrice) {
        Stock stock = holding.getStock();
        BigDecimal quantity = BigDecimal.valueOf(holding.getQuantity());
        BigDecimal investedAmount = holding.getAverageBuyingPrice().multiply(quantity);

        BigDecimal currentValue = currentPrice.multiply(quantity);
        BigDecimal profitLoss = currentValue.subtract(investedAmount);
        BigDecimal profitLossPercentage = profitLoss.multiply(BigDecimal.valueOf(100))
                .divide(investedAmount, 2, RoundingMode.HALF_UP);

        return new HoldingResponseDTO(
                stock.getStockId(),
                stock.getStockSymbol(),
                stock.getCompanyName(),
                stock.getCategory(),
                holding.getQuantity(),
                holding.getAverageBuyingPrice(),
                currentPrice,
                investedAmount,
                currentValue,
                profitLoss,
                profitLossPercentage
        );
    }
}