package com.pirimid.interns.stocktrading.DTO.stock;

import com.pirimid.interns.stocktrading.model.Stock;
import jakarta.validation.constraints.NotBlank;

public record CreateStockRequestDTO(@NotBlank String stockCode,
                                    @NotBlank String company,
                                    @NotBlank String category) {
    public static Stock to(CreateStockRequestDTO request) {
        return new Stock(request.stockCode(), request.company(), request.category());
    }
}
