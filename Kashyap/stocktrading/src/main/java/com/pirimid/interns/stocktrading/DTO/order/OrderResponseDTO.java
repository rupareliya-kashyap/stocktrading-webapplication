package com.pirimid.interns.stocktrading.DTO.order;

import com.pirimid.interns.stocktrading.model.Order;
import com.pirimid.interns.stocktrading.model.OrderType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

public record OrderResponseDTO(
        UUID orderId,
        UUID userId,
        UUID stockId,
        String stockCode,
        OrderType orderType,
        BigDecimal price,
        int quantity,
        BigDecimal totalAmount,
        LocalDateTime orderDate
) {
    public static OrderResponseDTO from(Order order) {
        BigDecimal totalAmount = order.getPrice()
                .multiply(BigDecimal.valueOf(order.getQuantity()))
                .setScale(2, RoundingMode.HALF_UP);

        return new OrderResponseDTO(
                order.getOrderId(),
                order.getUser().getUserId(),
                order.getStock().getStockId(),
                order.getStock().getStockCode(),
                order.getOrderType(),
                order.getPrice(),
                order.getQuantity(),
                totalAmount,
                order.getOrderDate()
        );
    }
}
