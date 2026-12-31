package com.pirimid.interns.stocktrading.repository;

import com.pirimid.interns.stocktrading.model.Stock;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

public interface StockPriceRepository {
    void savePrice(Stock stock, Instant timestamp, BigDecimal price) throws IOException;

    Optional<BigDecimal> getLatestPrice(Stock stock) throws IOException;

    void deleteOlderThan(Stock stock, Instant cutoff) throws IOException;
}
