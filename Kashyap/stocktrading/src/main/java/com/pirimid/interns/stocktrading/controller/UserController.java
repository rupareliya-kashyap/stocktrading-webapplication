package com.pirimid.interns.stocktrading.controller;

import com.pirimid.interns.stocktrading.DTO.user.AddFundsResponseDTO;
import com.pirimid.interns.stocktrading.DTO.user.CreateUserRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserAddFundsRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserDTO;
import com.pirimid.interns.stocktrading.DTO.user.CreateUserResponseDTO;
import com.pirimid.interns.stocktrading.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Validated
public class UserController {
    private final UserService userService;

    @PostMapping
    public ResponseEntity<CreateUserResponseDTO> createUser(@RequestBody @Valid CreateUserRequestDTO request) {
        CreateUserResponseDTO response = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserDTO> getUser(@PathVariable UUID userId) {
        UserDTO response = userService.findById(userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{userId}/funds")
    public ResponseEntity<AddFundsResponseDTO> addFunds(@PathVariable UUID userId,
                                                        @RequestBody @Valid UserAddFundsRequestDTO request) {
        AddFundsResponseDTO response = userService.addFunds(userId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<UserDTO> getUser(@RequestParam @NotBlank String username) {
        UserDTO response = userService.findByUsername(username);
        return ResponseEntity.ok(response);
    }
}
