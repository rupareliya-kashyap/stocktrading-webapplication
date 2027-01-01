package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.DTO.stock.CreateStockRequestDTO;
import com.pirimid.interns.stocktrading.DTO.stock.LiveStockDTO;
import com.pirimid.interns.stocktrading.exceptions.AlreadyExistsException;
import com.pirimid.interns.stocktrading.exceptions.ResourceNotFoundException;
import com.pirimid.interns.stocktrading.market.data.provider.MarketDataProvider;
import com.pirimid.interns.stocktrading.model.Stock;
import com.pirimid.interns.stocktrading.repository.StockRepository;
import com.pirimid.interns.stocktrading.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StockServiceImpl implements StockService {
    private final StockRepository stockRepository;
    private final StockPriceService stockPriceService;
    private final Optional<MarketDataProvider> marketDataProvider;

    @Override
    @Transactional
    public Stock createStock(CreateStockRequestDTO request) {
        String normalizedCode = request.stockCode().toUpperCase(Locale.ROOT);
        if (stockRepository.existsByStockCode(normalizedCode)) {
            throw new AlreadyExistsException("Stock code '" + normalizedCode + "' already exists");
        }
        if (stockRepository.existsByCompany(request.company())) {
            throw new AlreadyExistsException("Company '" + request.company() + "' already exists");
        }
        Stock stock = CreateStockRequestDTO.to(request);
        Stock saved = stockRepository.save(stock);
        marketDataProvider.ifPresent(provider -> provider.addStock(saved));
        return saved;
    }

    @Override
    public Stock findById(UUID stockId) {
        return stockRepository.findById(stockId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found with id: " + stockId));
    }

    @Override
    public Stock findByStockCode(String stockCode) {
        String normalizedCode = stockCode.toUpperCase(Locale.ROOT);
        return stockRepository.findByStockCode(normalizedCode)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found with code: " + normalizedCode));
    }

    @Override
    public LiveStockDTO getLiveStockPrice(String stockCode) {
        Stock stock = findByStockCode(stockCode);
        BigDecimal currentPrice = stockPriceService.getCurrentPrice(stock.getStockCode());

        return LiveStockDTO.from(stock, currentPrice);
    }
}
