package com.pirimid.interns.stocktrading.DTO.user;

import com.pirimid.interns.stocktrading.model.User;
import com.pirimid.interns.stocktrading.model.payments.PaymentProvider;

import java.math.BigDecimal;
import java.util.UUID;

public record AddFundsResponseDTO(
        UUID userId,
        String username,
        BigDecimal funds,
        UserDTO.PaymentProviderSummaryDTO paymentProviderSummary
) {
    public static AddFundsResponseDTO from(User user, PaymentProvider paymentProvider) {
        return new AddFundsResponseDTO(
                user.getUserId(),
                user.getUsername(),
                user.getFunds(),
                UserDTO.PaymentProviderSummaryDTO.from(paymentProvider)
        );
    }
}
