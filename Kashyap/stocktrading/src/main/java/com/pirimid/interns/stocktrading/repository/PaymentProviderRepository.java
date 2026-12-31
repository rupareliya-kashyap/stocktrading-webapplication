package com.pirimid.interns.stocktrading.repository;

import com.pirimid.interns.stocktrading.model.Status;
import com.pirimid.interns.stocktrading.model.payments.PaymentProvider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentProviderRepository extends JpaRepository<PaymentProvider, UUID> {
    List<PaymentProvider> findByUser_UserIdAndStatus(UUID userId, Status status);

    Optional<PaymentProvider> findByIdAndUser_UserIdAndStatus(UUID id, UUID userId, Status status);
}
