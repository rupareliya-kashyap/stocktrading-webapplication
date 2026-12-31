package com.pirimid.stocktradingapp.dto;


import com.pirimid.stocktradingapp.models.User;
import lombok.Data;

import java.util.UUID;

@Data
public class UserCreateDTO {
    private final String name;
    private final String email;
    private final String password;

    public static User ToUser(UserCreateDTO dto)
    {
        return User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .password(dto.getPassword())
                .build();
    }
}
