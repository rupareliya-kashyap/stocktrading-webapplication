package com.pirimid.interns.stocktrading.service;

import com.pirimid.interns.stocktrading.DTO.stock.CreateStockRequestDTO;
import com.pirimid.interns.stocktrading.DTO.stock.StockResponseDTO;
import com.pirimid.interns.stocktrading.model.Stock;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.UUID;

public interface StockService {
    Stock addStock(CreateStockRequestDTO requestDTO);
    Stock findByStockId(UUID stockId);
    Stock findByStockSymbol(String stockSymbol);
    List<Stock> getAllStocks();
    List<Stock> findByCategory(String category);
    StockResponseDTO getStockDetailsById(UUID stockId);
    StockResponseDTO getStockDetailsBySymbol(String stockSymbol);
    List<StockResponseDTO> getAllStockDetails();
    List<StockResponseDTO> getStockDetailsByCategory(String category);
}
