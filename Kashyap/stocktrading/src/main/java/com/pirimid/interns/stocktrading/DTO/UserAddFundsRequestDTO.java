package com.pirimid.interns.stocktrading.DTO;

import java.math.BigDecimal;
import java.util.UUID;

public record UserAddFundsRequestDTO(UUID userId, BigDecimal amount) {
}
