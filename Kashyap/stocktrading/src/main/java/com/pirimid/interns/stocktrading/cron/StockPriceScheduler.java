package com.pirimid.interns.stocktrading.cron;

import com.pirimid.interns.stocktrading.DTO.stock.LiveStockDTO;
import com.pirimid.interns.stocktrading.repository.StockPriceRepository;
import com.pirimid.interns.stocktrading.model.Stock;
import com.pirimid.interns.stocktrading.repository.StockRepository;
import com.pirimid.interns.stocktrading.service.impl.StockPriceService;
import com.pirimid.interns.stocktrading.service.impl.StockStreamService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

@Component
@RequiredArgsConstructor
public class StockPriceScheduler {

    private static final BigDecimal MIN_PRICE = new BigDecimal("0.01");

    private final StockRepository stockRepository;
    private final StockPriceRepository stockPriceRepository;
    private final StockPriceService stockPriceService;
    private final StockStreamService stockStreamService;

    @Scheduled(fixedRate = 5000)
    public void updatePrices() {
        Instant now = Instant.now();

        for (Stock stock : stockRepository.findAll()) {
            BigDecimal currentPrice = stockPriceService.getCurrentPrice(stock);
            double change = ThreadLocalRandom.current().nextDouble(-0.005, 0.005);
            BigDecimal newPrice = currentPrice
                    .multiply(BigDecimal.ONE.add(BigDecimal.valueOf(change)))
                    .setScale(2, RoundingMode.HALF_UP)
                    .max(MIN_PRICE);

            try {
                stockPriceRepository.savePrice(stock, now, newPrice);
                stockPriceService.updatePrice(stock, newPrice);
                stockStreamService.publish(LiveStockDTO.from(stock, newPrice));
            } catch (IOException e) {
                System.err.println("Failed to update price for " + stock.getStockCode() + ": " + e.getMessage());
            }
        }
    }
}
