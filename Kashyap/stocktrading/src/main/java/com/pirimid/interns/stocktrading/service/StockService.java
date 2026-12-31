package com.pirimid.interns.stocktrading.service;

import com.pirimid.interns.stocktrading.DTO.stock.CreateStockRequestDTO;
import com.pirimid.interns.stocktrading.model.Holding;
import com.pirimid.interns.stocktrading.model.Stock;

import java.util.UUID;

public interface StockService {
    Stock createStock(CreateStockRequestDTO request);

    Stock findById(UUID stockId);

    Stock findByStockCode(String stockCode);
}
