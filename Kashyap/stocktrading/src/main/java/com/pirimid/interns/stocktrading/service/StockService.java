package com.pirimid.interns.stocktrading.service;

import com.pirimid.interns.stocktrading.model.Holding;
import com.pirimid.interns.stocktrading.model.Stock;

import java.util.UUID;

public interface StockService {
    Stock createStock(String stockCode, String company, String category);

    Stock findById(UUID stockId);

    Stock findByStockCode(String stockCode);
}
