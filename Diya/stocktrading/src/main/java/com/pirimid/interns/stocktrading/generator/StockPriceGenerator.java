package com.pirimid.interns.stocktrading.generator;

import java.math.BigDecimal;

public interface StockPriceGenerator {
    BigDecimal generatePrice(BigDecimal previousPrice);
}
