package com.pirimid.interns.stocktrading.DTO.user;

import com.pirimid.interns.stocktrading.model.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateUserRequestDTO(
        @NotBlank
        @Size(min = 3, max = 30)
        @Pattern(regexp = "^[a-zA-Z0-9_]+$")
        String username,

        @NotBlank
        @Size(min = 6, max = 100)
        String password
) {
    public static User to(CreateUserRequestDTO request) {
        return new User(request.username(), request.password());
    }
}
