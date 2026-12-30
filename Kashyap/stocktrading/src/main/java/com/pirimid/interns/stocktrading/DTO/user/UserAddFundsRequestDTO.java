package com.pirimid.interns.stocktrading.DTO.user;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UserAddFundsRequestDTO(
        @NotNull @Positive BigDecimal amount
) {
}
