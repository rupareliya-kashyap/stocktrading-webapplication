package com.pirimid.interns.stocktrading.service;

import com.pirimid.interns.stocktrading.DTO.order.OrderRequestDTO;
import com.pirimid.interns.stocktrading.DTO.order.OrderResponseDTO;

public interface OrderService {
    OrderResponseDTO buyStock(OrderRequestDTO request);

    OrderResponseDTO sellStock(OrderRequestDTO request);
}
