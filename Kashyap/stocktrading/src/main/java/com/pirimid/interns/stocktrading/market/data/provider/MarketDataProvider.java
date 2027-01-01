package com.pirimid.interns.stocktrading.market.data.provider;

import com.pirimid.interns.stocktrading.model.Stock;

public interface MarketDataProvider {
    void connect();

    void disconnect();

    void addStock(Stock stock);
}
