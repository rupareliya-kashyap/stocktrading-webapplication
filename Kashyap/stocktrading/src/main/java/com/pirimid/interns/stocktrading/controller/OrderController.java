package com.pirimid.interns.stocktrading.controller;

import com.pirimid.interns.stocktrading.DTO.order.OrderRequestDTO;
import com.pirimid.interns.stocktrading.DTO.order.OrderResponseDTO;
import com.pirimid.interns.stocktrading.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/buy")
    public ResponseEntity<OrderResponseDTO> buyStock(@RequestBody @Valid OrderRequestDTO request) {
        OrderResponseDTO response = orderService.buyStock(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/sell")
    public ResponseEntity<OrderResponseDTO> sellStock(@RequestBody @Valid OrderRequestDTO request) {
        OrderResponseDTO response = orderService.sellStock(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
