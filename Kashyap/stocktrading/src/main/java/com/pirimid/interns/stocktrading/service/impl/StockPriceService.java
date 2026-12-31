package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.model.Stock;

import java.math.BigDecimal;

public class StockPriceService {
    public static BigDecimal getCurrentPrice(Stock stock) {
        return BigDecimal.valueOf(50);
    }
}
