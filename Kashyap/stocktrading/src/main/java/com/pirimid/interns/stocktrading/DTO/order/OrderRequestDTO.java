package com.pirimid.interns.stocktrading.DTO.order;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record OrderRequestDTO(
        @NotNull String stockCode,
        @Positive int quantity
) {
}
