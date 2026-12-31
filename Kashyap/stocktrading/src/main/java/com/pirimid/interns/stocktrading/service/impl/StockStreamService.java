package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.DTO.stock.LiveStockDTO;
import com.pirimid.interns.stocktrading.exceptions.ResourceNotFoundException;
import com.pirimid.interns.stocktrading.service.StockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
public class StockStreamService {
    private final StockService stockService;
    private final Map<String, Set<SseEmitter>> subscribers = new ConcurrentHashMap<>();
    private final AtomicInteger totalSubscribers = new AtomicInteger(0);

    public StockStreamService(StockService stockService) {
        this.stockService = stockService;
    }

    public SseEmitter subscribe(String stockCode) {
        String code = stockCode.trim().toUpperCase(Locale.ROOT);

        if (stockService.findByStockCode(code) == null) {
            throw new ResourceNotFoundException("Stock code not found");
        }

        SseEmitter emitter = new SseEmitter(0L);

        subscribers.compute(code, (key, emitters) -> {
            if (emitters == null) {
                emitters = ConcurrentHashMap.newKeySet();
            }

            if (emitters.add(emitter)) {
                int total = totalSubscribers.incrementAndGet();

                log.info(
                        "SUBSCRIBED | Stock={} | Connection={} | StockSubscribers={} | TotalSubscribers={}",
                        stockCode,
                        System.identityHashCode(emitter),
                        emitters.size(),
                        total
                );
            }
            return emitters;
        });

        emitter.onCompletion(
                () -> removeSubscriber(stockCode, emitter, "Completed")
        );

        emitter.onTimeout(
                () -> removeSubscriber(stockCode, emitter, "Timeout")
        );

        emitter.onError(
                exception -> removeSubscriber(stockCode, emitter, "Error")
        );

        return emitter;
    }

    public void publish(LiveStockDTO liveStockDTO) {
        String stockCode = liveStockDTO.stockCode();
        Set<SseEmitter> emitters = subscribers.get(stockCode);

        if (emitters == null) { return; }

        for (SseEmitter emitter : emitters) {
            try {

                emitter.send(
                        SseEmitter.event()
                                .name("stock-price")
                                .data(liveStockDTO)
                );

            } catch (IOException e) {
                removeSubscriber(stockCode, emitter, "WRITE_FAILED");
                log.debug("SSE write failed for {}", stockCode, e);
            } catch (IllegalStateException e) {
                removeSubscriber(stockCode, emitter, "EMITTER_UNAVAILABLE");
                log.debug("SSE emitter unavailable for {}", stockCode, e);
            }
        }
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
}
