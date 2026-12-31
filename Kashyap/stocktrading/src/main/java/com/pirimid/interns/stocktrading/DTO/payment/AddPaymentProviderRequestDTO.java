package com.pirimid.interns.stocktrading.DTO.payment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.Map;

public record AddPaymentProviderRequestDTO(
        @NotBlank String type,
        @NotEmpty Map<String, String> details
) {
}
