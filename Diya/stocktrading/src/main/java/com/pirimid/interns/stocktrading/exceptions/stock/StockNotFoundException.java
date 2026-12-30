package com.pirimid.interns.stocktrading.exceptions.stock;

public class StockNotFoundException extends RuntimeException {

    public StockNotFoundException(String message) {
        super(message);
    }
}