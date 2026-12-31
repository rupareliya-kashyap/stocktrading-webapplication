package com.pirimid.interns.stocktrading.service;

import com.pirimid.interns.stocktrading.DTO.user.AddFundsResponseDTO;
import com.pirimid.interns.stocktrading.DTO.user.CreateUserRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserAddFundsRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserDTO;
import com.pirimid.interns.stocktrading.DTO.user.CreateUserResponseDTO;
import com.pirimid.interns.stocktrading.model.User;

import java.util.UUID;

public interface UserService {
    CreateUserResponseDTO createUser(CreateUserRequestDTO request);

    UserDTO findById(UUID userId);

    AddFundsResponseDTO addFunds(UUID userId, UserAddFundsRequestDTO request);

    UserDTO findByUsername(String username);

    User getUserById(UUID userId);
}
