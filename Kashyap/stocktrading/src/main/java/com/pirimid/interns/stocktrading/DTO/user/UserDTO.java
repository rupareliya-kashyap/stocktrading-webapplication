package com.pirimid.interns.stocktrading.DTO.user;

import com.pirimid.interns.stocktrading.DTO.order.OrderResponseDTO;
import com.pirimid.interns.stocktrading.model.Holding;
import com.pirimid.interns.stocktrading.model.Status;
import com.pirimid.interns.stocktrading.model.Transaction;
import com.pirimid.interns.stocktrading.model.User;
import com.pirimid.interns.stocktrading.model.payments.PaymentProvider;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record UserDTO(
        UUID userId,
        String username,
        BigDecimal funds,
        Status status,
        List<HoldingSummaryDTO> holdings,
        List<OrderResponseDTO> orders,
        List<TransactionSummaryDTO> transactions,
        List<PaymentProviderSummaryDTO> paymentProviders
) {
    public record HoldingSummaryDTO(
            UUID id,
            UUID stockId,
            String stockCode,
            String company,
            int quantity,
            BigDecimal averageBuyPrice
    ) {
        public static HoldingSummaryDTO from(Holding holding) {
            return new HoldingSummaryDTO(
                    holding.getId(),
                    holding.getStock().getStockId(),
                    holding.getStock().getStockCode(),
                    holding.getStock().getCompany(),
                    holding.getQuantity(),
                    holding.getAverageBuyPrice()
            );
        }
    }

    public record TransactionSummaryDTO(
            UUID transactionId,
            UUID paymentProviderId,
            BigDecimal amount,
            LocalDateTime transactionTime
    ) {
        public static TransactionSummaryDTO from(Transaction tx) {
            return new TransactionSummaryDTO(
                    tx.getTransactionId(),
                    tx.getPaymentProvider().getId(),
                    tx.getAmount(),
                    tx.getTransactionTime()
            );
        }
    }

    public record PaymentProviderSummaryDTO(
            UUID id,
            String type,
            Status status,
            Map<String, String> details
    ) {
        public static PaymentProviderSummaryDTO from(PaymentProvider provider) {
            return new PaymentProviderSummaryDTO(
                    provider.getId(),
                    provider.getClass().getSimpleName(),
                    provider.getStatus(),
                    provider.getDetails()
            );
        }
    }

    public static UserDTO from(User user) {
        return new UserDTO(
                user.getUserId(),
                user.getUsername(),
                user.getFunds(),
                user.getStatus(),
                user.getAllHoldings().values().stream().map(HoldingSummaryDTO::from).toList(),
                user.getOrders().stream().map(OrderResponseDTO::from).toList(),
                user.getTransactions().stream().map(TransactionSummaryDTO::from).toList(),
                user.getPaymentProviders().stream().map(PaymentProviderSummaryDTO::from).toList()
        );
    }
}
