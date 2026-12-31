package com.pirimid.interns.stocktrading.exceptions;

public class TradeRejectedException extends RuntimeException{
    public TradeRejectedException(String message)
    {
        super(message);
    }
}
