package com.pirimid.interns.stocktrading.market.data.provider;

import com.pirimid.interns.stocktrading.DTO.stock.LiveStockDTO;
import com.pirimid.interns.stocktrading.DTO.stock.PriceEntry;
import com.pirimid.interns.stocktrading.model.Stock;
import com.pirimid.interns.stocktrading.repository.StockRepository;
import com.pirimid.interns.stocktrading.background.cron.PricePersistenceBuffer;
import com.pirimid.interns.stocktrading.service.impl.StockPriceService;
import com.pirimid.interns.stocktrading.service.impl.StockStreamService;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "market.provider",
        havingValue = "twelvedata"
)
public class TwelveDataMarketProvider extends TextWebSocketHandler implements MarketDataProvider {

    private final StockPriceService stockPriceService;
    private final PricePersistenceBuffer pricePersistenceBuffer;
    private final StockRepository stockRepository;
    private final StockStreamService stockStreamService;
    private final ObjectMapper objectMapper;

    private final StandardWebSocketClient webSocketClient = new StandardWebSocketClient();
    private final RestClient restClient = RestClient.create();
    private final AtomicBoolean connecting = new AtomicBoolean(false);
    private final Map<String, Stock> trackedStocks = new ConcurrentHashMap<>();
    private final Object sendLock = new Object();

    private volatile WebSocketSession session;
    private volatile boolean stopped;

    @Value("${market.twelvedata.api-key}")
    private String apiKey;

    @Value("${market.twelvedata.url}")
    private String url;

    @Value("${market.twelvedata.rest-url}")
    private String restUrl;

    @EventListener(ApplicationReadyEvent.class)
    @Order(1)
    public void loadSymbolsFromDatabase() {
        trackedStocks.clear();
        List<Stock> stocks = stockRepository.findAll();
        for (Stock stock : stocks) {
            trackedStocks.put(stock.getStockCode().trim().toUpperCase(Locale.ROOT), stock);
        }
        log.info("Loaded {} stock symbol(s) from database: {}", trackedStocks.size(), trackedStocks.keySet());
        fetchInitialPrices(trackedStocks.keySet());
    }

    @Override
    @EventListener(ApplicationReadyEvent.class)
    @Order(2)
    public void connect() {
        if (stopped || isConnected() || 
            trackedStocks.isEmpty() ||
            !connecting.compareAndSet(false, true)
        ) {
            return;
        }

        String endPoint = url + "?apikey=" + apiKey;

        try {
            webSocketClient.execute(this, endPoint)
                    .whenComplete((sessionResp, error) -> {
                        if (error != null) {
                            connecting.set(false);
                            log.warn("Market data connection failed: {}", error.getClass().getSimpleName());
                        }
                    });
        } catch (RuntimeException ex) {
            connecting.set(false);
            log.warn("Unable to initiate market data connection", ex);
        }
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        connecting.set(false);

        if (stopped) {
            session.close();
            return;
        }

        String symbols = String.join(",", trackedStocks.keySet());
        if (symbols.isEmpty()) {
            log.warn("No symbols to subscribe to");
            session.close();
            return;
        }

        String subscription = objectMapper.writeValueAsString(
                Map.of(
                        "action", "subscribe",
                        "params", Map.of("symbols", symbols)
                )
        );

        sendSafely(session, new TextMessage(subscription));
        this.session = session;

        log.info("Market data connection established");
        log.info("Requested subscriptions: {}", symbols);
    }

    @Override
    public void addStock(Stock stock) {
        CompletableFuture.runAsync(() -> {
            String stockCode = stock.getStockCode().trim().toUpperCase(Locale.ROOT);
            trackedStocks.put(stockCode, stock);
            fetchInitialPrices(List.of(stockCode));

            WebSocketSession current = this.session;
            if (current == null || !current.isOpen()) {
                log.info("Tracked new stock {}; will subscribe when WebSocket connects", stockCode);
                return;
            }

            try {
                String subscription = objectMapper.writeValueAsString(
                        Map.of(
                                "action", "subscribe",
                                "params", Map.of("symbols", stockCode)
                        )
                );
                sendSafely(current, new TextMessage(subscription));
                log.info("Subscribed to newly added stock: {}", stockCode);
            } catch (IOException | IllegalStateException ex) {
                log.warn("Failed to subscribe to newly added stock {}: {}", stockCode, ex.getMessage());
            }
        });
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) {
        JsonNode data;
        try {
            data = objectMapper.readTree(message.getPayload());
        } catch (RuntimeException ex) {
            log.warn("Ignoring malformed market data message");
            return;
        }

        String event = data.path("event").asString("");

        if ("subscribe-status".equals(event)) {
            log.info("Subscription status: {}", data);
            return;
        }

        if (!"price".equals(event)) {
            return;
        }

        String rawSymbol = data.path("symbol").asString("");
        String rawPrice = data.path("price").asString("");
        long rawTimestamp = data.path("timestamp").asLong(-1L);

        if (rawSymbol.isBlank() || rawPrice.isBlank() || rawTimestamp <= 0L) {
            log.warn("Ignoring incomplete price event: {}", data);
            return;
        }

        String stockCode = rawSymbol.trim().toUpperCase(Locale.ROOT);
        Stock stock = trackedStocks.get(stockCode);
        if (stock == null) {
            log.debug("Ignoring price event for untracked symbol: {}", stockCode);
            return;
        }

        BigDecimal price;
        try {
            price = new BigDecimal(rawPrice);
        } catch (NumberFormatException ex) {
            log.warn("Ignoring invalid price '{}' for {}", rawPrice, stockCode);
            return;
        }
        if (price.signum() <= 0) {
            return;
        }

        Instant timestamp = Instant.ofEpochSecond(rawTimestamp);

        // 1. Update in-memory cache immediately
        if (!stockPriceService.updatePrice(stockCode, price))
            return; // return if no price change

        // 2. Publish to SSE subscribers (dispatched async by StockStreamService)
        stockStreamService.publish(LiveStockDTO.from(stock, price));

        // 3. Enqueue for shared non-blocking batch persistence
        pricePersistenceBuffer.enqueue(new PriceEntry(stockCode, timestamp, price));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        connecting.set(false);
        if (this.session == session) {
            this.session = null;
        }
        log.warn("Market data connection closed: {}", status.getCode());
    }

    @Override
    @PreDestroy
    public void disconnect() {
        stopped = true;

        WebSocketSession current = this.session;
        if (current != null && current.isOpen()) {
            try {
                current.close();
            } catch (IOException ex) {
                log.warn("Failed to close market data connection");
            }
        }
    }

    private void fetchInitialPrices(Collection<String> symbols) {
        if (symbols.isEmpty()) {
            return;
        }

        String joinedSymbols = String.join(",", symbols);

        try {
            String responseBody = restClient.get()
                    .uri(restUrl + "?symbol={symbol}&apikey={apikey}", joinedSymbols, apiKey)
                    .retrieve()
                    .body(String.class);

            if (responseBody == null || responseBody.isBlank()) {
                log.warn("Empty response while fetching initial prices");
                return;
            }

            JsonNode root = objectMapper.readTree(responseBody);
            Instant now = Instant.now();

            // Single-symbol response: { "price": "189.50" }
            if (symbols.size() == 1 && root.has("price")) {
                String symbol = symbols.iterator().next();
                cacheInitialPrice(symbol, root.path("price").asString(""), now);
                return;
            }

            // Multi-symbol response: { "AAPL": { "price": "189.50" }, ... }
            for (String symbol : symbols) {
                JsonNode node = root.path(symbol);
                if (node.has("price")) {
                    cacheInitialPrice(symbol, node.path("price").asString(""), now);
                } else {
                    log.warn("No initial price returned for symbol {}: {}", symbol, node);
                }
            }
        } catch (RuntimeException ex) {
            log.warn("Unable to fetch initial prices from Twelve Data REST API: {}", ex.getMessage());
        }
    }

    private void cacheInitialPrice(String stockCode, String rawPrice, Instant timestamp) {
        try {
            BigDecimal price = new BigDecimal(rawPrice);
            if (price.signum() > 0) {
                stockPriceService.updatePrice(stockCode, price);
                pricePersistenceBuffer.enqueue(new PriceEntry(stockCode, timestamp, price));
                log.info("Cached initial price | {} = {}", stockCode, price);
            }
        } catch (NumberFormatException ex) {
            log.warn("Invalid initial price '{}' for {}", rawPrice, stockCode);
        }
    }

    private boolean isConnected() {
        WebSocketSession current = this.session;
        return current != null && current.isOpen();
    }

    private void sendSafely(WebSocketSession target, TextMessage message) throws IOException {
        synchronized (sendLock) {
            target.sendMessage(message);
        }
    }

    @Scheduled(fixedDelay = 10000)
    public void maintainConnection() {
        if (stopped) {
            return;
        }

        WebSocketSession current = this.session;
        if (current == null || !current.isOpen()) {
            connect();
            return;
        }

        try {
            sendSafely(current, new TextMessage("{\"action\":\"heartbeat\"}"));
        } catch (IOException | IllegalStateException ex) {
            log.warn("Market data heartbeat failed");
            try {
                current.close();
            } catch (IOException ignored) {
                // Connection is already unavailable
            }
        }
    }
}
