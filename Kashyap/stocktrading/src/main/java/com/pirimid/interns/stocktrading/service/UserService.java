package com.pirimid.interns.stocktrading.service;

import com.pirimid.interns.stocktrading.DTO.payment.AddPaymentProviderRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.CreateUserRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserAddFundsRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserResponseDTO;
import com.pirimid.interns.stocktrading.model.User;

import java.util.List;
import java.util.UUID;

public interface UserService {
    UserResponseDTO createUser(CreateUserRequestDTO request);

    UserDTO findById(UUID userId);

    UserResponseDTO addFunds(UUID userId, UserAddFundsRequestDTO request);

    UserDTO findByUsername(String username);

    User getUserById(UUID userId);

    UserDTO.PaymentProviderSummaryDTO addPaymentProvider(UUID userId, AddPaymentProviderRequestDTO request);

    List<UserDTO.PaymentProviderSummaryDTO> getPaymentProvider(UUID userId);
}
