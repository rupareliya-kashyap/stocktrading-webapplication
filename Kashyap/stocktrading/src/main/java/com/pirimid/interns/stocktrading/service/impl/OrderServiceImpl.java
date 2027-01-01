package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.DTO.order.OrderRequestDTO;
import com.pirimid.interns.stocktrading.DTO.order.OrderResponseDTO;
import com.pirimid.interns.stocktrading.model.Holding;
import com.pirimid.interns.stocktrading.model.Order;
import com.pirimid.interns.stocktrading.model.OrderType;
import com.pirimid.interns.stocktrading.model.Stock;
import com.pirimid.interns.stocktrading.model.User;
import com.pirimid.interns.stocktrading.repository.OrderRepository;
import com.pirimid.interns.stocktrading.service.OrderService;
import com.pirimid.interns.stocktrading.service.StockService;
import com.pirimid.interns.stocktrading.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final UserService userService;
    private final StockService stockService;
    private final StockPriceService stockPriceService;

    private BigDecimal getCurrentPrice(Stock stock) {
        BigDecimal price = stockPriceService.getCurrentPrice(stock.getStockCode());
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("Invalid market price for stock: " + stock.getStockCode());
        }
        return price;
    }

    @Override
    @Transactional
    public OrderResponseDTO buyStock(UUID userId, OrderRequestDTO request) {
        User user = userService.getUserById(userId);
        Stock stock = stockService.findByStockCode(request.stockCode());

        BigDecimal currentPrice = getCurrentPrice(stock);
        BigDecimal totalCost = currentPrice
                .multiply(BigDecimal.valueOf(request.quantity()))
                .setScale(2, RoundingMode.HALF_UP);

        if (user.getFunds().compareTo(totalCost) < 0) {
            throw new IllegalStateException("Insufficient funds");
        }

        user.setFunds(user.getFunds().subtract(totalCost));

        Holding existingHolding = user.getHolding(stock);
        if (existingHolding != null) {
            existingHolding.addShare(currentPrice, request.quantity());
        } else {
            user.addHolding(stock, new Holding(user, stock, request.quantity(), currentPrice));
        }

        Order order = new Order(user, stock, OrderType.BUY, currentPrice, request.quantity());
        user.addOrder(order);

        Order savedOrder = orderRepository.save(order);
        return OrderResponseDTO.from(savedOrder);
    }

    @Override
    @Transactional
    public OrderResponseDTO sellStock(UUID userId, OrderRequestDTO request) {
        User user = userService.getUserById(userId);
        Stock stock = stockService.findByStockCode(request.stockCode());

        Holding holding = user.getHolding(stock);
        if (holding == null || holding.getQuantity() < request.quantity()) {
            throw new IllegalStateException("Insufficient shares to sell");
        }

        BigDecimal currentPrice = getCurrentPrice(stock);
        BigDecimal totalProceeds = currentPrice
                .multiply(BigDecimal.valueOf(request.quantity()))
                .setScale(2, RoundingMode.HALF_UP);

        if (holding.getQuantity() == request.quantity()) {
            user.removeHolding(stock);
        } else {
            holding.reduceShares(request.quantity());
        }

        user.setFunds(user.getFunds().add(totalProceeds));

        Order order = new Order(user, stock, OrderType.SELL, currentPrice, request.quantity());
        user.addOrder(order);

        Order savedOrder = orderRepository.save(order);
        return OrderResponseDTO.from(savedOrder);
    }
}
