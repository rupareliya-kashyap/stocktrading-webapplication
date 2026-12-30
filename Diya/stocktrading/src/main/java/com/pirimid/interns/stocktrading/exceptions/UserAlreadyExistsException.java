package com.pirimid.interns.stocktrading.exceptions;

import com.pirimid.interns.stocktrading.DTO.user.UserResponseDTO;

public class UserAlreadyExistsException extends RuntimeException{
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
