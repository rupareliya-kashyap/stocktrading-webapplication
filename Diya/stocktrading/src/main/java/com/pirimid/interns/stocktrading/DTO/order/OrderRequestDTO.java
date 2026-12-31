package com.pirimid.interns.stocktrading.DTO.order;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record OrderRequestDTO(
        @NotNull(message = "Stock ID is required")
        UUID stockId,

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be greater than zero")
        Integer quantity

){
}