package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.DTO.stock.LiveStockDTO;
import com.pirimid.interns.stocktrading.exceptions.ResourceNotFoundException;
import com.pirimid.interns.stocktrading.model.Stock;
import com.pirimid.interns.stocktrading.repository.StockRepository;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
public class StockStreamService {

    private static final long EMITTER_TIMEOUT_MS = 10 * 60 * 1000L;   // 10 minutes
    private static final long RECONNECT_TIME_MS = 3000L;              // 3 seconds (browser EventSource)

    private final Map<String, Set<SseEmitter>> subscribers = new ConcurrentHashMap<>();
    private final AtomicInteger totalSubscribers = new AtomicInteger(0);
    private final ExecutorService sseExecutor = Executors.newFixedThreadPool(4);

    private final StockRepository stockRepository;
    private final StockPriceService stockPriceService;

    public StockStreamService(StockRepository stockRepository, StockPriceService stockPriceService) {
        this.stockRepository = stockRepository;
        this.stockPriceService = stockPriceService;
    }

    public SseEmitter subscribe(String stockCode) {
        String correctStockCode = stockCode.trim().toUpperCase(Locale.ROOT);
        Stock stock = stockRepository.findByStockCode(correctStockCode)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found with code: " + correctStockCode));

        SseEmitter emitter = new SseEmitter(EMITTER_TIMEOUT_MS);

        emitter.onCompletion(() -> removeSubscriber(correctStockCode, emitter, "Completed"));
        emitter.onTimeout(() -> {
            removeSubscriber(correctStockCode, emitter, "Timeout");
            emitter.complete();
        });
        emitter.onError(exception -> {
            removeSubscriber(correctStockCode, emitter, "Error");
            emitter.complete();
        });

        subscribers.compute(correctStockCode, (key, emitters) -> {
            if (emitters == null) {
                emitters = ConcurrentHashMap.newKeySet();
            }

            if (emitters.add(emitter)) {
                int total = totalSubscribers.incrementAndGet();

                log.info(
                        "SUBSCRIBED | Stock={} | Connection={} | StockSubscribers={} | TotalSubscribers={}",
                        correctStockCode,
                        System.identityHashCode(emitter),
                        emitters.size(),
                        total
                );
            }
            return emitters;
        });

        // Send initial price immediately on connect
        BigDecimal currentPrice = stockPriceService.getCurrentPrice(stock.getStockCode());
        LiveStockDTO initialData = LiveStockDTO.from(stock, currentPrice);
        sendEvent(
                correctStockCode,
                emitter,
                SseEmitter.event()
                        .reconnectTime(RECONNECT_TIME_MS)
                        .name("stock-price")
                        .data(initialData)
        );

        return emitter;
    }

    public void publish(LiveStockDTO liveStockDTO) {
        String stockCode = liveStockDTO.stockCode();
        Set<SseEmitter> emitters = subscribers.get(stockCode);

        if (emitters == null) {
            return;
        }

        for (SseEmitter emitter : emitters) {
            sendEvent(
                    stockCode,
                    emitter,
                    SseEmitter.event()
                            .name("stock-price")
                            .data(liveStockDTO)
            );
        }
    }

    @Scheduled(fixedRate = 20_000)
    public void heartbeat() {
        for (var entry : subscribers.entrySet()) {
            String stockCode = entry.getKey();
            for (SseEmitter emitter : entry.getValue()) {
                sendEvent(stockCode, emitter, SseEmitter.event().comment("heartbeat"));
            }
        }
    }

    public void sendEvent(String stockCode, SseEmitter emitter, SseEmitter.SseEventBuilder event) {
        sseExecutor.execute(() -> {
            synchronized (emitter) {
                try {
                    emitter.send(event);
                } catch (IOException e) {
                    removeSubscriber(stockCode, emitter, "WRITE_FAILED");
                    log.debug("SSE write failed for {}", stockCode, e);
                } catch (IllegalStateException e) {
                    removeSubscriber(stockCode, emitter, "EMITTER_UNAVAILABLE");
                    log.debug("SSE emitter unavailable for {}", stockCode, e);
                }
            }
        });
    }

    private void removeSubscriber(String stockCode, SseEmitter emitter, String reason) {
        subscribers.computeIfPresent(stockCode, (key, emitters) -> {
            if (emitters.remove(emitter)) {
                int total = totalSubscribers.decrementAndGet();

                log.info(
                        "UNSUBSCRIBED | Stock={} | Connection={} | Reason={} | StockSubscribers={} | TotalSubscribers={}",
                        stockCode,
                        System.identityHashCode(emitter),
                        reason,
                        emitters.size(),
                        total
                );
            }
            return emitters.isEmpty() ? null : emitters;
        });
    }

    @PreDestroy
    public void shutdown() {
        sseExecutor.shutdown();
    }
}
