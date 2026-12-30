package com.pirimid.interns.stocktrading.repository;

import com.pirimid.interns.stocktrading.model.Status;
import com.pirimid.interns.stocktrading.model.payments.PaymentProvider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PaymentProviderRepository extends JpaRepository<PaymentProvider, UUID> {
    // All payment providers for a user
    List<PaymentProvider> findByUser_UserId(UUID userId);

    // Only ACTIVE payment providers (ignores CLOSED / BLOCKED)
    List<PaymentProvider> findByUser_UserIdAndStatus(UUID userId, Status status);
}
