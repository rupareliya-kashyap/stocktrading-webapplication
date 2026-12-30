package com.pirimid.interns.stocktrading.DTO.user;

import java.math.BigDecimal;
import java.util.UUID;

import com.pirimid.interns.stocktrading.model.payments.PaymentProvider;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UserAddFundsRequestDTO(
        @NotNull UUID paymentProviderId,
        @NotNull @Positive BigDecimal amount
) {
}
