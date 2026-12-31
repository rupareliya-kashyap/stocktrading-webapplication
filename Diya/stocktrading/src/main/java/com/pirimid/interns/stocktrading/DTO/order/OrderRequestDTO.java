package com.pirimid.interns.stocktrading.DTO.order;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record OrderRequestDTO(
        @NotNull(message = "Stock symbol is required")
        String stockSymbol,

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be greater than zero")
        Integer quantity

){
}