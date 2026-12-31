package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.DTO.stock.LiveStockDTO;
import com.pirimid.interns.stocktrading.repository.StockPriceRepository;
import com.pirimid.interns.stocktrading.model.Stock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class StockPriceService {

    private static final BigDecimal DEFAULT_PRICE = new BigDecimal("100.00");

    private final StockPriceRepository stockPriceRepository;
    private final ConcurrentHashMap<String, BigDecimal> latestPrices = new ConcurrentHashMap<>();
    private final StockStreamService stockStreamService;

    public BigDecimal getCurrentPrice(Stock stock) {
        return latestPrices.computeIfAbsent(stock.getStockCode(), code -> {
            try {
                return stockPriceRepository.getLatestPrice(stock).orElse(DEFAULT_PRICE);
            } catch (IOException e) {
                return DEFAULT_PRICE;
            }
        });
    }

    public void updatePrice(Stock stock, BigDecimal newPrice) {
        latestPrices.put(stock.getStockCode(), newPrice);
        LiveStockDTO liveStockDTO = LiveStockDTO.from(stock, newPrice);
        stockStreamService.publish(liveStockDTO);
    }
}
