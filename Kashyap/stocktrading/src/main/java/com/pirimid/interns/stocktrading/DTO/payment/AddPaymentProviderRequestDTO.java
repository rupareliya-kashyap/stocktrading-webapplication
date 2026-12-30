package com.pirimid.interns.stocktrading.DTO.payment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record AddPaymentProviderRequestDTO(
        @NotBlank String type,
        @NotNull Map<String, String> details
) {
}
