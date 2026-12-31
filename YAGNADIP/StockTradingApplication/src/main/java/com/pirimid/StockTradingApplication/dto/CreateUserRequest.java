package com.pirimid.StockTradingApplication.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class CreateUserRequest {

    @NotBlank
    private String userName;

    @NotBlank
    @Email(message = "Enter valid Email")
    private String email;

    @NotBlank
    @Length(min = 8, max = 12,message = "password must be between 8 to 12 characters")
    private String password;

}
