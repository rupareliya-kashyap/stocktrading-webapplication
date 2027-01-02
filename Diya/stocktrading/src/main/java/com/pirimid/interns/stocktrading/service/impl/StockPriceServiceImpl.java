package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.generator.StockPriceGenerator;
import com.pirimid.interns.stocktrading.model.Stock;
import com.pirimid.interns.stocktrading.repository.StockPriceRepository;
import com.pirimid.interns.stocktrading.service.StockPriceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StockPriceServiceImpl implements StockPriceService {

    private final StockPriceRepository stockPriceRepository;
    private final StockPriceGenerator stockPriceGenerator;

    @Override
    public void updatePrice(Stock stock) {
        String stockSymbol = stock.getStockSymbol();

        try {
            BigDecimal previousPrice = stockPriceRepository.readLatestPrice(stockSymbol)
                                        .orElse(stock.getInitialPrice());
            BigDecimal newPrice = stockPriceGenerator.generatePrice(previousPrice);
            stockPriceRepository.append(stockSymbol, newPrice);

        } catch (IOException e) {
            throw new UncheckedIOException("Failed to update price for " + stockSymbol, e);
        }
    }

    @Override
    public BigDecimal getCurrentPrice(String stockSymbol) {
        return findCurrentPrice(stockSymbol)
                .orElseThrow(() -> new IllegalStateException("Stock price unavailable for " + stockSymbol));
    }

    @Override
    public Optional<BigDecimal> findCurrentPrice(String stockSymbol) {
        try {
            return stockPriceRepository.readLatestPrice(stockSymbol);
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Failed to read price for " + stockSymbol, e);
        }
    }
}