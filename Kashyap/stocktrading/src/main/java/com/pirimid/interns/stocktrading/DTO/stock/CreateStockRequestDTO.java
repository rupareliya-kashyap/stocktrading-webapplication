package com.pirimid.interns.stocktrading.DTO.stock;

import jakarta.validation.constraints.NotBlank;

public record CreateStockRequestDTO(@NotBlank String stockCode,
                                    @NotBlank String company,
                                    @NotBlank String category) {
}
