package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.DTO.order.OrderRequestDTO;
import com.pirimid.interns.stocktrading.DTO.order.OrderResponseDTO;
import com.pirimid.interns.stocktrading.exceptions.ResourceNotFoundException;
import com.pirimid.interns.stocktrading.exceptions.TradeRejectedException;
import com.pirimid.interns.stocktrading.model.*;
import com.pirimid.interns.stocktrading.repository.OrderRepository;
import com.pirimid.interns.stocktrading.service.OrderService;
import com.pirimid.interns.stocktrading.service.StockService;
import com.pirimid.interns.stocktrading.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserService userService;
    private final StockService stockService;

    @Override
    @Transactional
    public OrderResponseDTO buyStock(UUID userId, OrderRequestDTO request) {

        validateQuantity(request.quantity());

        User user = userService.getUserOrThrow(userId);
        Stock stock = stockService.findByStockSymbol(request.stockSymbol());

        BigDecimal currentPrice = getCurrentPrice(stock);
        BigDecimal totalAmount = calculateTotalAmount(currentPrice, request.quantity());

        if (user.getAvailableFunds().compareTo(totalAmount) < 0) {
            throw new TradeRejectedException("Insufficient funds");
        }

        user.setAvailableFunds(user.getAvailableFunds().subtract(totalAmount));
        user.addHolding(stock, request.quantity(), currentPrice);

        return saveOrder(user, stock, OrderType.BUY, request.quantity(), currentPrice, totalAmount);
    }

    @Override
    @Transactional
    public OrderResponseDTO sellStock(UUID userId, OrderRequestDTO request) {
        validateQuantity(request.quantity());

        User user = userService.getUserOrThrow(userId);
        Stock stock = stockService.findByStockSymbol(request.stockSymbol());

        Holding holding = user.getHolding(stock);

        if (holding == null) {
            throw new ResourceNotFoundException("Holding not found");
        }

        if (holding.getQuantity() < request.quantity()) {
            throw new TradeRejectedException("Insufficient shares to sell");
        }

        BigDecimal currentPrice = getCurrentPrice(stock);
        BigDecimal totalAmount = calculateTotalAmount(currentPrice, request.quantity());

        user.removeHolding(stock, request.quantity());
        user.setAvailableFunds(user.getAvailableFunds().add(totalAmount));

        return saveOrder(user, stock, OrderType.SELL, request.quantity(), currentPrice, totalAmount);
    }

    private BigDecimal getCurrentPrice(Stock stock) {
        BigDecimal price = stock.getInitialPrice();
        if (price == null || price.signum() <= 0) {
            throw new IllegalStateException("Invalid stock price");
        }
        return price;
    }

    private BigDecimal calculateTotalAmount(BigDecimal price, int quantity) {
        return price.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    private void validateQuantity(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new TradeRejectedException("Quantity must be greater than zero");
        }
    }

    private OrderResponseDTO saveOrder(User user, Stock stock, OrderType orderType, int quantity,
                                       BigDecimal price, BigDecimal amount)
    {
        Order order = new Order(user, stock, orderType, quantity, price, amount);
        user.addOrder(order);
        Order savedOrder = orderRepository.saveAndFlush(order);
        return OrderResponseDTO.from(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getOrderHistory(UUID userId) {

        userService.getUserOrThrow(userId);

        return orderRepository.findAllByUser_UserIdOrderByOrderTimeDesc(userId)
                .stream()
                .map(OrderResponseDTO::from)
                .toList();
    }
}