package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.DTO.stock.CreateStockRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.CreateUserRequestDTO;
import com.pirimid.interns.stocktrading.model.Stock;
import com.pirimid.interns.stocktrading.model.User;
import com.pirimid.interns.stocktrading.repository.StockRepository;
import com.pirimid.interns.stocktrading.repository.UserRepository;
import com.pirimid.interns.stocktrading.service.StockService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class StockServiceImpl implements StockService {
    private final StockRepository stockRepository;
    private final UserRepository userRepository;

    public StockServiceImpl(StockRepository stockRepository, UserRepository userRepository) {
        this.stockRepository = stockRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public Stock createStock(CreateStockRequestDTO request) {
        Stock stock = CreateStockRequestDTO.to(request);
        return stockRepository.save(stock);
    }

    @Override
    public Stock findById(UUID stockId) {
        return stockRepository.findById(stockId).
                orElseThrow(() -> new RuntimeException("Stock Not Found"));
    }

    @Override
    public Stock findByStockCode(String stockCode) {
        return stockRepository.findByStockCode(stockCode)
                .orElseThrow(() -> new RuntimeException("Stock Not Found"));
    }
}
