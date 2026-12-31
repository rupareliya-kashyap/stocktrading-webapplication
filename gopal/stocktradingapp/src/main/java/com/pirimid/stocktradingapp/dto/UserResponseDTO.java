package com.pirimid.stocktradingapp.dto;


import com.pirimid.stocktradingapp.models.User;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class UserResponseDTO {
    private  final UUID id;
    private final String name;
    private final String email;
    private final BigDecimal balance;

    public static UserResponseDTO ToUserResponseDTO(User user) {
        return  UserResponseDTO.builder()
                .name(user.getName())
                .id(user.getId())
                .email(user.getEmail())
                .balance(user.getBalance()).build();
    }
}
