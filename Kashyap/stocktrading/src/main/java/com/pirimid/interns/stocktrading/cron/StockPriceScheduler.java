package com.pirimid.interns.stocktrading.cron;

import com.pirimid.interns.stocktrading.DTO.stock.LiveStockDTO;
import com.pirimid.interns.stocktrading.DTO.stock.PriceEntry;
import com.pirimid.interns.stocktrading.model.Stock;
import com.pirimid.interns.stocktrading.repository.StockPriceRepository;
import com.pirimid.interns.stocktrading.repository.StockRepository;
import com.pirimid.interns.stocktrading.service.impl.StockPriceService;
import com.pirimid.interns.stocktrading.service.impl.StockStreamService;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class StockPriceScheduler {

    private static final BigDecimal MIN_PRICE = new BigDecimal("0.01");
    private static final int PERSISTENCE_QUEUE_CAPACITY = 100;

    private final StockRepository stockRepository;
    private final StockPriceRepository stockPriceRepository;
    private final StockPriceService stockPriceService;
    private final StockStreamService stockStreamService;

    private final ExecutorService persistenceExecutor = new ThreadPoolExecutor(
            1,
            1,
            0L,
            TimeUnit.MILLISECONDS,
            new ArrayBlockingQueue<>(PERSISTENCE_QUEUE_CAPACITY),
            (runnable, executor) -> log.warn("Price persistence queue is full; dropping batch")
    );

    @Scheduled(fixedRate = 5000)
    public void updatePrices() {
        Instant now = Instant.now();
        List<PriceEntry> batch = new ArrayList<>();

        for (Stock stock : stockRepository.findAll()) {
            BigDecimal currentPrice = stockPriceService.getCurrentPrice(stock);
            double change = ThreadLocalRandom.current().nextDouble(-0.005, 0.005);
            BigDecimal newPrice = currentPrice
                    .multiply(BigDecimal.ONE.add(BigDecimal.valueOf(change)))
                    .setScale(2, RoundingMode.HALF_UP)
                    .max(MIN_PRICE);

            // 1. Update in-memory cache immediately
            stockPriceService.updatePrice(stock, newPrice);

            // 2. Enqueue async SSE broadcast
            stockStreamService.publish(LiveStockDTO.from(stock, newPrice));

            // 3. Collect for async batch persistence
            batch.add(new PriceEntry(stock, now, newPrice));
        }

        if (!batch.isEmpty()) {
            persistenceExecutor.execute(() -> {
                try {
                    stockPriceRepository.savePrices(batch);
                } catch (IOException e) {
                    log.error("Failed to save price batch of size {}", batch.size(), e);
                }
            });
        }
    }

    @PreDestroy
    public void shutdown() {
        persistenceExecutor.shutdown();
    }
}
