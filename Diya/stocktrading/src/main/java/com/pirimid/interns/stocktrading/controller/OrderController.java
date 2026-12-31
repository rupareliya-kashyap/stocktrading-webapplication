package com.pirimid.interns.stocktrading.controller;

import com.pirimid.interns.stocktrading.DTO.order.OrderRequestDTO;
import com.pirimid.interns.stocktrading.DTO.order.OrderResponseDTO;
import com.pirimid.interns.stocktrading.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users/{userId}/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/buy")
    public ResponseEntity<OrderResponseDTO> buyStock(@PathVariable UUID userId,
                                                     @Valid @RequestBody OrderRequestDTO requestDTO)
    {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.buyStock(userId,requestDTO));
    }

    @PostMapping("/sell")
    public ResponseEntity<OrderResponseDTO> sellStock(@PathVariable UUID userId,
                                                     @Valid @RequestBody OrderRequestDTO requestDTO)
    {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.sellStock(userId,requestDTO));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponseDTO>> getOrderHistory(@PathVariable UUID userId)
    {
        return ResponseEntity.ok(orderService.getOrderHistory(userId));
    }
}
