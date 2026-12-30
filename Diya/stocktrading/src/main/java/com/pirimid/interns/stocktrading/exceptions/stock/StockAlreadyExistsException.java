package com.pirimid.interns.stocktrading.exceptions.stock;

public class StockAlreadyExistsException extends RuntimeException {

    public StockAlreadyExistsException(String message) {
        super(message);
    }
}