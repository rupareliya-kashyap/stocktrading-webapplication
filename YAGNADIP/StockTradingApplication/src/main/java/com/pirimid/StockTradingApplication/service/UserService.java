package com.pirimid.StockTradingApplication.service;

import com.pirimid.StockTradingApplication.dto.CreateUserRequest;
import com.pirimid.StockTradingApplication.dto.UserResponce;
import com.pirimid.StockTradingApplication.model.User;

import java.math.BigDecimal;
import java.util.UUID;

public interface UserService {
    public UserResponce createUser(CreateUserRequest userRequest);
    public BigDecimal increaseFunds(UUID userId, BigDecimal amount);
    public BigDecimal deductFunds(UUID userId, BigDecimal amount);
    public boolean hasSufficientFunds(UUID userId, BigDecimal amount);
    public User getUserById(UUID userId);
}
