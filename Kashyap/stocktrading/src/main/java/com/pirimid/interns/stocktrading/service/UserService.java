package com.pirimid.interns.stocktrading.service;

import com.pirimid.interns.stocktrading.DTO.user.CreateUserRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserResponseDTO;
import com.pirimid.interns.stocktrading.model.User;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface UserService {
    UserResponseDTO createUser(CreateUserRequestDTO request);

    User findById(UUID userId);

    User addFunds(UUID userId, BigDecimal amount);

    User findByUsername(String username);
}
