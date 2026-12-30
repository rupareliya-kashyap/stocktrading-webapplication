package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.DTO.stock.CreateStockRequestDTO;
import com.pirimid.interns.stocktrading.model.Stock;
import com.pirimid.interns.stocktrading.repository.StockRepository;
import com.pirimid.interns.stocktrading.service.StockService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
public class StockServiceImpl implements StockService {
    private final StockRepository stockRepository;

    public StockServiceImpl(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Override
    @Transactional
    public Stock createStock(CreateStockRequestDTO request) {
        Stock stock = CreateStockRequestDTO.to(request);
        return stockRepository.save(stock);
    }

    @Override
    public Stock findById(UUID stockId) {
        return stockRepository.findById(stockId)
                .orElseThrow(() -> new RuntimeException("Stock Not Found"));
    }

    @Override
    public Stock findByStockCode(String stockCode) {
        return stockRepository.findByStockCode(stockCode.toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new RuntimeException("Stock Not Found"));
    }
}
