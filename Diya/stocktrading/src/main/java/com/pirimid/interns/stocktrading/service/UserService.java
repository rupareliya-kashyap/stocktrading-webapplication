package com.pirimid.interns.stocktrading.service;

import com.pirimid.interns.stocktrading.DTO.user.CreateUserRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserResponseDTO;

import java.math.BigDecimal;
import java.util.UUID;

public interface UserService {
    UserResponseDTO addUser(CreateUserRequestDTO request);
    UserResponseDTO findByUserId(UUID userId);
    UserResponseDTO findByUsername(String username);
    UserResponseDTO addFunds(UUID userId, BigDecimal funds);
    UserResponseDTO deductFunds(UUID userId, BigDecimal funds);
}
