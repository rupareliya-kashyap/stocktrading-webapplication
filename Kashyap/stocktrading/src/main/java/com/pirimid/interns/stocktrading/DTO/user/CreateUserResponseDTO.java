package com.pirimid.interns.stocktrading.DTO.user;

import com.pirimid.interns.stocktrading.model.Status;
import com.pirimid.interns.stocktrading.model.User;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateUserResponseDTO(UUID userId, String username, BigDecimal funds, Status status) {
    public static CreateUserResponseDTO from (User user) {
        return new CreateUserResponseDTO(
                user.getUserId(),
                user.getUsername(),
                user.getFunds(),
                user.getStatus()
        );
    }
}