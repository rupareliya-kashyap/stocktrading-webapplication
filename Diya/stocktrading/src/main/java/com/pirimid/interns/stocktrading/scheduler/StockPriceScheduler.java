package com.pirimid.interns.stocktrading.scheduler;

import com.pirimid.interns.stocktrading.event.StockCreatedEvent;
import com.pirimid.interns.stocktrading.model.Stock;
import com.pirimid.interns.stocktrading.service.StockPriceService;
import com.pirimid.interns.stocktrading.service.StockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ScheduledFuture;

@Component
@Slf4j
@RequiredArgsConstructor
public class StockPriceScheduler implements ApplicationRunner {

    private final TaskScheduler taskScheduler;
    private final StockService stockService;
    private final StockPriceService stockPriceService;
    private final ConcurrentMap<String, ScheduledFuture<?>> tasks = new ConcurrentHashMap<>();

    @Value("${stock.price.update-interval}")
    private Duration interval;

    @Override
    public void run(ApplicationArguments args) {
        stockService.getAllStocks().forEach(this::registerStock);
    }

    public void registerStock(Stock stock) {
        tasks.computeIfAbsent(stock.getStockSymbol(), symbol ->
                taskScheduler.scheduleAtFixedRate(() -> update(stock), interval)
        );
    }

    private void update(Stock stock) {
        try {
            stockPriceService.updatePrice(stock);
            log.debug("Updated price for {}", stock.getStockSymbol());

        } catch (RuntimeException e) {
            log.error("Failed to update price for {}", stock.getStockSymbol(), e);
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleStockCreated(StockCreatedEvent event) {

        registerStock(event.stock());

        log.info("Price generation started for {}",
                event.stock().getStockSymbol());
    }
}