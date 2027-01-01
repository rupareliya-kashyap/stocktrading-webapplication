package com.pirimid.interns.stocktrading.background.cron;

import com.pirimid.interns.stocktrading.DTO.stock.PriceEntry;
import com.pirimid.interns.stocktrading.repository.StockPriceRepository;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

@Slf4j
@Component
@RequiredArgsConstructor
public class PricePersistenceBuffer {

    private static final int QUEUE_CAPACITY = 1000;
    private static final int MAX_BATCH_SIZE = 500;

    private final StockPriceRepository stockPriceRepository;
    private final BlockingQueue<PriceEntry> queue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);

    public void enqueue(PriceEntry entry) {
        if (!queue.offer(entry)) {
            log.warn("Price persistence queue is full; dropping update for {}", entry.stockCode());
        }
    }

    @Scheduled(fixedDelay = 2000)
    public void flush() {
        List<PriceEntry> batch = new ArrayList<>(MAX_BATCH_SIZE);
        queue.drainTo(batch, MAX_BATCH_SIZE);

        if (batch.isEmpty()) {
            return;
        }

        try {
            stockPriceRepository.savePrices(batch);
        } catch (IOException | RuntimeException ex) {
            log.error("Failed to save price batch of size {}", batch.size(), ex);
        }
    }

    @PreDestroy
    public void shutdown() {
        while (!queue.isEmpty()) {
            flush();
        }
    }
}
