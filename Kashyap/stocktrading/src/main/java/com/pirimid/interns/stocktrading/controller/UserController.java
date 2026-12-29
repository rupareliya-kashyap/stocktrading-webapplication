package com.pirimid.interns.stocktrading.controller;

import com.pirimid.interns.stocktrading.DTO.CeateUserRequestDTO;
import com.pirimid.interns.stocktrading.DTO.CreateUserResponseDTO;
import com.pirimid.interns.stocktrading.DTO.UserAddFundsRequestDTO;
import com.pirimid.interns.stocktrading.model.User;
import com.pirimid.interns.stocktrading.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    public  UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public CreateUserResponseDTO createUser(@RequestBody @Valid CeateUserRequestDTO request) {
        User user = userService.createUser(request.username(), request.password());
        return CreateUserResponseDTO.from(user);
    }

    @GetMapping("/{userId}")
    public CreateUserResponseDTO getUser(@PathVariable UUID userId) {
        User user = userService.findById(userId);
        return CreateUserResponseDTO.from(user);
    }

    @PostMapping("/funds")
    public CreateUserResponseDTO addFunds(@RequestBody @Valid UserAddFundsRequestDTO request) {
        User user = userService.addFunds(request.userId(), request.amount());
        return CreateUserResponseDTO.from(user);
    }
}
