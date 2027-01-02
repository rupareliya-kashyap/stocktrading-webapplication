package com.pirimid.interns.stocktrading.service;

import com.pirimid.interns.stocktrading.model.Stock;

import java.math.BigDecimal;

public interface StockPriceService {

    void updatePrice(Stock stock);

    BigDecimal getCurrentPrice(String stockSymbol);
}