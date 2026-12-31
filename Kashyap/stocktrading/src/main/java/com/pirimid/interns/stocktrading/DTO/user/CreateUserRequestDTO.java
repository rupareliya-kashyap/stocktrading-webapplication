package com.pirimid.interns.stocktrading.DTO.user;

import com.pirimid.interns.stocktrading.model.User;
import jakarta.validation.constraints.NotBlank;

public record CreateUserRequestDTO(
        @NotBlank String username,
        @NotBlank String password
) {
    public static User to(CreateUserRequestDTO request) {
        return new User(request.username(), request.password());
    }
}
