package com.pirimid.interns.stocktrading.DTO.stock;

import java.math.BigDecimal;
import java.time.Instant;

public record PriceEntry(String stockCode, Instant timestamp, BigDecimal price) {}
