package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.repository.StockPriceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class StockPriceService {

    private static final BigDecimal DEFAULT_PRICE = new BigDecimal("100.00");

    private final StockPriceRepository stockPriceRepository;
    private final ConcurrentHashMap<String, BigDecimal> latestPrices = new ConcurrentHashMap<>();

    public BigDecimal getCurrentPrice(String stockCode) {
        return latestPrices.computeIfAbsent(stockCode, code -> {
            try {
                return stockPriceRepository.getLatestPrice(stockCode).orElse(DEFAULT_PRICE);
            } catch (IOException e) {
                return DEFAULT_PRICE;
            }
        });
    }

    public boolean updatePrice(String stockCode, BigDecimal newPrice) {
        boolean[] changed = {false};

        latestPrices.compute(stockCode, (key, currentPrice) -> {
            if (currentPrice == null || currentPrice.compareTo(newPrice) != 0) {
                changed[0] = true;
                return newPrice;
            }
            return currentPrice;
        });

        return changed[0];
    }
}
