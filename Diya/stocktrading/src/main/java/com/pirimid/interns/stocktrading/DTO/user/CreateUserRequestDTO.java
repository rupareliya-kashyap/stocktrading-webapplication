package com.pirimid.interns.stocktrading.DTO.user;

import com.pirimid.interns.stocktrading.model.User;
import jakarta.validation.constraints.NotBlank;

public record CreateUserRequestDTO(@NotBlank(message = "Username is required") String username,
                                   @NotBlank(message = "Password is required") String password)
{
    public static User to(CreateUserRequestDTO requestDTO)
    {
        return new User(requestDTO.username, requestDTO.password);
    }
}