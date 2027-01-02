package com.pirimid.interns.stocktrading.event;

import com.pirimid.interns.stocktrading.model.Stock;

public record StockCreatedEvent(Stock stock) {
}