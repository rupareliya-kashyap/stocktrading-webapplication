package com.pirimid.interns.stocktrading.DTO.stock;

import com.pirimid.interns.stocktrading.model.Stock;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateStockRequestDTO(
        @NotBlank(message = "Stock symbol is required")
        String stockSymbol,

        @NotBlank(message = "Company name is required")
        String companyName,

        @NotBlank(message = "Company category is required")
        String category,

        @NotNull(message = "Initial price is required")
        @Positive(message = "Initial price must be greater than zero")
        @Digits(integer = 17, fraction = 2, message = "Invalid initial price precision")
        BigDecimal initialPrice) {
    public static Stock to(CreateStockRequestDTO requestDTO)
    {
        return new Stock(requestDTO.stockSymbol(), requestDTO.companyName(), requestDTO.category(),
                requestDTO.initialPrice());
    }
}
