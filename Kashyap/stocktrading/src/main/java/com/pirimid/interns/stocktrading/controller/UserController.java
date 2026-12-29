package com.pirimid.interns.stocktrading.controller;

import com.pirimid.interns.stocktrading.DTO.user.CeateUserRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserResponseDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserAddFundsRequestDTO;
import com.pirimid.interns.stocktrading.model.User;
import com.pirimid.interns.stocktrading.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public UserResponseDTO createUser(@RequestBody @Valid CeateUserRequestDTO request) {
        User user = userService.createUser(request.username(), request.password());
        return UserResponseDTO.from(user);
    }

    @GetMapping("/{userId}")
    public UserDTO getUser(@PathVariable UUID userId) {
        User user = userService.findById(userId);
        return UserDTO.from(user);
    }

    @PostMapping("/funds")
    public UserResponseDTO addFunds(@RequestBody @Valid UserAddFundsRequestDTO request) {
        User user = userService.addFunds(request.userId(), request.amount());
        return UserResponseDTO.from(user);
    }
}
