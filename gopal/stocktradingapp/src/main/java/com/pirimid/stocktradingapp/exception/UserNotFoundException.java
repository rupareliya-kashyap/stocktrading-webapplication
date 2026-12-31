package com.pirimid.stocktradingapp.exception;

public class UserNotFoundException extends  RuntimeException
{
    public UserNotFoundException(String message)
    {
        super(message);
    }
}
