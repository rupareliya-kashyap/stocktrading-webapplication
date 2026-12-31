package com.pirimid.interns.stocktrading.service;

import com.pirimid.interns.stocktrading.DTO.order.OrderRequestDTO;
import com.pirimid.interns.stocktrading.DTO.order.OrderResponseDTO;

import java.util.List;
import java.util.UUID;

public interface OrderService {
    OrderResponseDTO buyStock(UUID userId, OrderRequestDTO request);
    OrderResponseDTO sellStock(UUID userId, OrderRequestDTO request);
    List<OrderResponseDTO> getOrderHistory(UUID userId);
}