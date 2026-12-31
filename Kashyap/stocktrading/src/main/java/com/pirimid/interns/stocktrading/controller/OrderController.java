package com.pirimid.interns.stocktrading.controller;

import com.pirimid.interns.stocktrading.DTO.order.OrderRequestDTO;
import com.pirimid.interns.stocktrading.DTO.order.OrderResponseDTO;
import com.pirimid.interns.stocktrading.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/{userId}/buy")
    public ResponseEntity<OrderResponseDTO> buyStock(@PathVariable UUID userId,
                                                     @RequestBody @Valid OrderRequestDTO request) {
        OrderResponseDTO order = orderService.buyStock(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @PostMapping("/{userId}/sell")
    public ResponseEntity<OrderResponseDTO> sellStock(@PathVariable UUID userId,
                                                      @RequestBody @Valid OrderRequestDTO request) {
        OrderResponseDTO order = orderService.sellStock(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }
}
