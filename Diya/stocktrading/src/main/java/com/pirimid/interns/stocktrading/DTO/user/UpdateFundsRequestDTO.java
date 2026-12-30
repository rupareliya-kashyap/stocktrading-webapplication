package com.pirimid.interns.stocktrading.DTO.user;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record UpdateFundsRequestDTO(
                @NotNull(message = "User ID is required")
                UUID userId,
                @NotNull(message = "Amount is required")
                @Positive(message = "Amount must be greater than zero")
                @Digits(integer = 17, fraction = 2)
                BigDecimal amount
){
}
