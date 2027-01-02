package com.pirimid.interns.stocktrading.generator;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class RandomStockPriceGenerator implements StockPriceGenerator {
    private static final BigDecimal PRICE_VARIATION = new BigDecimal("0.10");

    @Override
    public BigDecimal generatePrice(BigDecimal previousPrice) {

        if (previousPrice == null || previousPrice.signum() <= 0) {
            throw new IllegalArgumentException("Invalid previous price");
        }
        BigDecimal price = previousPrice.setScale(2, RoundingMode.UNNECESSARY);

        long maxChange = price.multiply(PRICE_VARIATION).movePointRight(2).setScale(0, RoundingMode.DOWN)
                .longValueExact();
        long randomChange = ThreadLocalRandom.current().nextLong(-maxChange, maxChange + 1);

        return price.add(BigDecimal.valueOf(randomChange, 2));
    }
}
