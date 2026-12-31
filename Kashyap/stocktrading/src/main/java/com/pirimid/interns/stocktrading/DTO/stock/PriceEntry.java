package com.pirimid.interns.stocktrading.DTO.stock;

import com.pirimid.interns.stocktrading.model.Stock;

import java.math.BigDecimal;
import java.time.Instant;

public record PriceEntry(Stock stock, Instant timestamp, BigDecimal price) {}
