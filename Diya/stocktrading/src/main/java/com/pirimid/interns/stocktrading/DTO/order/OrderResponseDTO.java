package com.pirimid.interns.stocktrading.DTO.order;

import com.pirimid.interns.stocktrading.model.Order;
import com.pirimid.interns.stocktrading.model.OrderType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record OrderResponseDTO(UUID orderId, UUID userId, UUID stockId, String stockSymbol, OrderType orderType,
        int quantity, BigDecimal executionPrice, BigDecimal totalAmount, LocalDateTime orderTime)
{
    public static OrderResponseDTO from(Order order)
    {
        return new OrderResponseDTO(
                order.getOrderId(),
                order.getUser().getUserId(),
                order.getStock().getStockId(),
                order.getStock().getStockSymbol(),
                order.getOrderType(),
                order.getQuantity(),
                order.getExecutionPrice(),
                order.getTotalAmount(),
                order.getOrderTime()
        );
    }
}