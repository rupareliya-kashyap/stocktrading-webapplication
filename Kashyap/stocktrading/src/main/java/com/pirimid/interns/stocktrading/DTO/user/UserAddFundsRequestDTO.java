package com.pirimid.interns.stocktrading.DTO.user;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UserAddFundsRequestDTO(
        @NotNull UUID userId,
        @NotNull @Positive BigDecimal amount
) {
}
