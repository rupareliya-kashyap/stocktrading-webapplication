package com.pirimid.stocktradingapp.service;


import com.pirimid.stocktradingapp.dto.UserCreateDTO;
import com.pirimid.stocktradingapp.dto.UserResponseDTO;
import com.pirimid.stocktradingapp.models.User;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface UserService {
    UserResponseDTO createUser(UserCreateDTO user);
    List<UserResponseDTO> getAllUsers();
    UserResponseDTO addBalance(UUID id,BigDecimal amount);
    boolean checkBalance(UUID id,BigDecimal balance);
    User getById(UUID id);
    UserResponseDTO deductBalance(UUID id,BigDecimal amount);
}
