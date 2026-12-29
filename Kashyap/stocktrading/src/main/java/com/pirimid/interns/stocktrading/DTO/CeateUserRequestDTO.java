package com.pirimid.interns.stocktrading.DTO;

import jakarta.validation.constraints.NotBlank;

public record CeateUserRequestDTO(
        @NotBlank String username,
        @NotBlank String password
) {}
