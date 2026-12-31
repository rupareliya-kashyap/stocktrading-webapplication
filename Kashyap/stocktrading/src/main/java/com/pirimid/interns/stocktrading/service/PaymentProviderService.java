package com.pirimid.interns.stocktrading.service;

import com.pirimid.interns.stocktrading.DTO.payment.AddPaymentProviderRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserDTO;
import com.pirimid.interns.stocktrading.model.payments.PaymentProvider;

import java.util.List;
import java.util.UUID;

public interface PaymentProviderService {
    UserDTO.PaymentProviderSummaryDTO addPaymentProvider(UUID userId, AddPaymentProviderRequestDTO request);

    List<UserDTO.PaymentProviderSummaryDTO> getActivePaymentProviders(UUID userId);

    PaymentProvider findByIdAndUserId(UUID paymentProviderId, UUID userId);
}
