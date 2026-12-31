package com.pirimid.interns.stocktrading.DTO.portfolio;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record PortfolioResponseDTO(
        UUID userId,
        String username,
        BigDecimal availableFunds,
        BigDecimal totalInvestedAmount,
        List<HoldingResponseDTO> holdings

) {
}