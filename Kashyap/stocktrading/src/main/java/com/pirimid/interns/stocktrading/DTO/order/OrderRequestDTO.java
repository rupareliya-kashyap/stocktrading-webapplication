package com.pirimid.interns.stocktrading.DTO.order;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderRequestDTO(
        @NotNull String stockCode,
        @Positive int quantity
) {
}
