package com.pirimid.interns.stocktrading.DTO.stock;

import com.pirimid.interns.stocktrading.model.Stock;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateStockRequestDTO(
        @NotBlank
        @Size(min = 1, max = 10)
        @Pattern(regexp = "^[A-Za-z0-9/.]+$")
        String stockCode,

        @NotBlank
        @Size(max = 100)
        String company,

        @NotBlank
        @Size(max = 100)
        String category
) {
    public static Stock to(CreateStockRequestDTO request) {
        return new Stock(request.stockCode(), request.company(), request.category());
    }
}
