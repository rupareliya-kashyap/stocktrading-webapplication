package com.pirimid.interns.stocktrading.controller;

import com.pirimid.interns.stocktrading.DTO.portfolio.PortfolioResponseDTO;
import com.pirimid.interns.stocktrading.DTO.user.UpdateFundsRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.CreateUserRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserResponseDTO;
import com.pirimid.interns.stocktrading.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserResponseDTO> addUser(@Valid @RequestBody CreateUserRequestDTO request)
    {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.addUser(request));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponseDTO> findByUserId(@PathVariable UUID userId)
    {
        return ResponseEntity.ok(userService.findByUserId(userId));
    }

    @GetMapping
    public ResponseEntity<UserResponseDTO> findByUsername(@RequestParam String username)
    {
        return ResponseEntity.ok(userService.findByUsername(username));
    }

    @PostMapping("/funds/add")
    public ResponseEntity<UserResponseDTO> addFunds(@Valid @RequestBody UpdateFundsRequestDTO request) {
        return ResponseEntity.ok(userService.addFunds(request));
    }

    @GetMapping("/{userId}/portfolio")
    public ResponseEntity<PortfolioResponseDTO> getPortfolio(
            @PathVariable UUID userId) {

        return ResponseEntity.ok(userService.getPortfolio(userId));
    }
}
