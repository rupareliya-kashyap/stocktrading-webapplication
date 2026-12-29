package com.pirimid.interns.stocktrading.DTO.user;

import com.pirimid.interns.stocktrading.model.Holding;
import com.pirimid.interns.stocktrading.model.Order;
import com.pirimid.interns.stocktrading.model.Stock;
import com.pirimid.interns.stocktrading.model.Transaction;
import com.pirimid.interns.stocktrading.model.User;
import com.pirimid.interns.stocktrading.model.payments.PaymentProvider;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record UserDTO(UUID userId, String username, BigDecimal funds,
                      Map<Stock, Holding> holdings, List<Order> orders,
                      List<Transaction> transactions, List<PaymentProvider> paymentProviders) {
    public static UserDTO from(User user) {
        return new UserDTO(
                user.getUserId(),
                user.getUsername(),
                user.getFunds(),
                user.getAllHoldings(),
                user.getOrders(),
                user.getTransactions(),
                user.getPaymentProviders()
        );
    }
}
