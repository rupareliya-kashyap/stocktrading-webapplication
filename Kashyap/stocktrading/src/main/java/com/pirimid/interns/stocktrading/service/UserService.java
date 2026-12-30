package com.pirimid.interns.stocktrading.service;

import com.pirimid.interns.stocktrading.DTO.user.CreateUserRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserResponseDTO;
import com.pirimid.interns.stocktrading.model.User;

import java.math.BigDecimal;
import java.util.UUID;

public interface UserService {
    UserResponseDTO createUser(CreateUserRequestDTO request);

    UserDTO findById(UUID userId);

    User addFunds(UUID userId, BigDecimal amount);

    UserDTO findByUsername(String username);

    User getUserById(UUID userId);
}
