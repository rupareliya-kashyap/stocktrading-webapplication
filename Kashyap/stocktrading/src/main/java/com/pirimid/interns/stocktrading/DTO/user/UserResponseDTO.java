package com.pirimid.interns.stocktrading.DTO.user;

import com.pirimid.interns.stocktrading.model.Status;
import com.pirimid.interns.stocktrading.model.User;

import java.math.BigDecimal;
import java.util.UUID;

public record UserResponseDTO(UUID userId, String username, BigDecimal funds, Status status) {
    public static UserResponseDTO from (User user) {
        return new UserResponseDTO(
                user.getUserId(),
                user.getUsername(),
                user.getFunds(),
                user.getStatus()
        );
    }
}