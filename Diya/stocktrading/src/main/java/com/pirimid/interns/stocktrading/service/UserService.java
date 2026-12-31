package com.pirimid.interns.stocktrading.service;

import com.pirimid.interns.stocktrading.DTO.portfolio.PortfolioResponseDTO;
import com.pirimid.interns.stocktrading.DTO.user.UpdateFundsRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.CreateUserRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserResponseDTO;
import com.pirimid.interns.stocktrading.model.User;

import java.util.UUID;

public interface UserService {
    UserResponseDTO addUser(CreateUserRequestDTO request);
    UserResponseDTO findByUserId(UUID userId);
    UserResponseDTO findByUsername(String username);
    UserResponseDTO addFunds(UpdateFundsRequestDTO updateFundsRequestDTO);
    User getUserOrThrow(UUID userId);
    PortfolioResponseDTO getPortfolio(UUID userId);
}
