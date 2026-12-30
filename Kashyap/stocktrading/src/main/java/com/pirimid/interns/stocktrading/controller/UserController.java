package com.pirimid.interns.stocktrading.controller;

import com.pirimid.interns.stocktrading.DTO.payment.AddPaymentProviderRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.CreateUserRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserResponseDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserAddFundsRequestDTO;
import com.pirimid.interns.stocktrading.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(@RequestBody @Valid CreateUserRequestDTO request) {
        UserResponseDTO response = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserDTO> getUser(@PathVariable UUID userId) {
        UserDTO response = userService.findById(userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{userId}/funds")
    public ResponseEntity<UserResponseDTO> addFunds(
            @PathVariable UUID userId,
            @RequestBody @Valid UserAddFundsRequestDTO request) {
        UserResponseDTO response = userService.addFunds(userId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<UserDTO> getUser(@RequestParam String username) {
        UserDTO response = userService.findByUsername(username);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{userId}/payment-providers")
    public ResponseEntity<UserDTO.PaymentProviderSummaryDTO> addPaymentProvider(@PathVariable UUID userId,
                                                                                @RequestBody @Valid AddPaymentProviderRequestDTO request) {
        UserDTO.PaymentProviderSummaryDTO response = userService.addPaymentProvider(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{userId}/payment-providers")
    public ResponseEntity<List<UserDTO.PaymentProviderSummaryDTO>> getPaymentProvider(@PathVariable UUID userId) {
        List<UserDTO.PaymentProviderSummaryDTO> response = userService.getPaymentProvider(userId);
        return ResponseEntity.ok(response);
    }
}
