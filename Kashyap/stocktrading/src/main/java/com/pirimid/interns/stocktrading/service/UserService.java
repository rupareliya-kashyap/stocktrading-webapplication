package com.pirimid.interns.stocktrading.service;

import com.pirimid.interns.stocktrading.model.User;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface UserService {
    User createUser(String username, String password);

    User findById(UUID userId);

    User addFunds(UUID userId, BigDecimal amount);
}
