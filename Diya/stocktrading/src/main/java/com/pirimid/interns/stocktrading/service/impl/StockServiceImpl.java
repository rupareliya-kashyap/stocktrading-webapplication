package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.DTO.stock.CreateStockRequestDTO;
import com.pirimid.interns.stocktrading.exceptions.stock.StockAlreadyExistsException;
import com.pirimid.interns.stocktrading.exceptions.stock.StockNotFoundException;
import com.pirimid.interns.stocktrading.model.Stock;
import com.pirimid.interns.stocktrading.repository.StockRepository;
import com.pirimid.interns.stocktrading.service.StockService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StockServiceImpl implements StockService {
    private final StockRepository stockRepository;

    @Transactional
    @Override
    public Stock addStock(CreateStockRequestDTO requestDTO) {
        Stock stock = CreateStockRequestDTO.to(requestDTO);

        if (stockRepository.existsByStockSymbol(stock.getStockSymbol())) {
            throw new StockAlreadyExistsException("Stock symbol already exists");
        }

        if (stockRepository.existsByCompanyName(stock.getCompanyName())) {
            throw new StockAlreadyExistsException("Company name already exists");
        }

        return stockRepository.save(stock);
    }

    @Override
    public Stock findByStockId(UUID stockId) {
        return stockRepository.findById(stockId)
                .orElseThrow(() -> new StockNotFoundException("Stock not found"));
    }

    @Override
    public Stock findByStockSymbol(String stockSymbol) {
        return stockRepository.findByStockSymbol(stockSymbol.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new StockNotFoundException("Stock not found"));
    }

    @Override
    public List<Stock> getAllStocks() {
        return stockRepository.findAll();
    }

    @Override
    public List<Stock> findByCategory(String category) {
        return stockRepository.findAllByCategoryIgnoreCase(category.trim());
    }
}
