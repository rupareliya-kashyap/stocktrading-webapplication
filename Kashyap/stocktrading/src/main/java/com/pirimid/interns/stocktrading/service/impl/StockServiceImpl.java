package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.DTO.stock.CreateStockRequestDTO;
import com.pirimid.interns.stocktrading.exceptions.AlreadyExistsException;
import com.pirimid.interns.stocktrading.exceptions.ResourceNotFoundException;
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
        String normalizedCode = request.stockCode().toUpperCase(Locale.ROOT);
        if (stockRepository.existsByStockCode(normalizedCode)) {
            throw new AlreadyExistsException("Stock code '" + normalizedCode + "' already exists");
        }
        if (stockRepository.existsByCompany(request.company())) {
            throw new AlreadyExistsException("Company '" + request.company() + "' already exists");
        }
        Stock stock = CreateStockRequestDTO.to(request);
        return stockRepository.save(stock);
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
}
