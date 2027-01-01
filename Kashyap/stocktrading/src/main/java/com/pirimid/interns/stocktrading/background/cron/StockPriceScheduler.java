package com.pirimid.interns.stocktrading.background.cron;

import com.pirimid.interns.stocktrading.DTO.stock.LiveStockDTO;
import com.pirimid.interns.stocktrading.DTO.stock.PriceEntry;
import com.pirimid.interns.stocktrading.model.Stock;
import com.pirimid.interns.stocktrading.repository.StockRepository;
import com.pirimid.interns.stocktrading.service.impl.StockPriceService;
import com.pirimid.interns.stocktrading.service.impl.StockStreamService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "market.provider",
        havingValue = "simulated",
        matchIfMissing = true
)
public class StockPriceScheduler {

    private static final BigDecimal MIN_PRICE = new BigDecimal("0.01");

    private final StockRepository stockRepository;
    private final StockPriceService stockPriceService;
    private final StockStreamService stockStreamService;
    private final PricePersistenceBuffer pricePersistenceBuffer;

    @Scheduled(fixedRate = 5000)
    public void updatePrices() {
        Instant now = Instant.now();

        for (Stock stock : stockRepository.findAll()) {
            BigDecimal currentPrice = stockPriceService.getCurrentPrice(stock.getStockCode());
            double change = ThreadLocalRandom.current().nextDouble(-0.005, 0.005);
            BigDecimal newPrice = currentPrice
                    .multiply(BigDecimal.ONE.add(BigDecimal.valueOf(change)))
                    .setScale(2, RoundingMode.HALF_UP)
                    .max(MIN_PRICE);

            // 1. Update in-memory cache immediately
            stockPriceService.updatePrice(stock.getStockCode(), newPrice);

            // 2. Enqueue async SSE broadcast
            stockStreamService.publish(LiveStockDTO.from(stock, newPrice));

            // 3. Enqueue for shared non-blocking batch persistence
            pricePersistenceBuffer.enqueue(new PriceEntry(stock.getStockCode(), now, newPrice));
        }
    }
}
