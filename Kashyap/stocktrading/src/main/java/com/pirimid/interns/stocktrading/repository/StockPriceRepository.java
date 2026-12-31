package com.pirimid.interns.stocktrading.repository;

import com.pirimid.interns.stocktrading.DTO.stock.PriceEntry;
import com.pirimid.interns.stocktrading.model.Stock;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface StockPriceRepository {
    void savePrice(Stock stock, Instant timestamp, BigDecimal price) throws IOException;

    void savePrices(List<PriceEntry> entries) throws IOException;

    Optional<BigDecimal> getLatestPrice(Stock stock) throws IOException;
}
