package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.DTO.payment.AddPaymentProviderRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserDTO;
import com.pirimid.interns.stocktrading.exceptions.ResourceNotFoundException;
import com.pirimid.interns.stocktrading.model.Status;
import com.pirimid.interns.stocktrading.model.User;
import com.pirimid.interns.stocktrading.model.payments.PaymentProvider;
import com.pirimid.interns.stocktrading.repository.PaymentProviderRepository;
import com.pirimid.interns.stocktrading.repository.UserRepository;
import com.pirimid.interns.stocktrading.service.PaymentProviderService;
import com.pirimid.interns.stocktrading.service.payment.PaymentProviderStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PaymentProviderServiceImpl implements PaymentProviderService {
    private final PaymentProviderRepository paymentProviderRepository;
    private final UserRepository userRepository;
    private final Map<String, PaymentProviderStrategy> paymentStrategies;

    public PaymentProviderServiceImpl(PaymentProviderRepository paymentProviderRepository,
                                      UserRepository userRepository,
                                      List<PaymentProviderStrategy> strategyList) {
        this.paymentProviderRepository = paymentProviderRepository;
        this.userRepository = userRepository;
        this.paymentStrategies = strategyList.stream()
                .collect(Collectors.toMap(
                        strategy -> strategy.getType().toUpperCase(Locale.ROOT),
                        strategy -> strategy
                ));
    }

    @Override
    @Transactional
    public UserDTO.PaymentProviderSummaryDTO addPaymentProvider(UUID userId, AddPaymentProviderRequestDTO request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        if (user.getStatus() != Status.ACTIVE) {
            throw new IllegalStateException("User account is not active");
        }

        PaymentProviderStrategy strategy = paymentStrategies.get(request.type().toUpperCase(Locale.ROOT));
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported payment type: " + request.type());
        }

        PaymentProvider provider = strategy.create(user, request.details());
        user.addPaymentProvider(provider);
        PaymentProvider saved = paymentProviderRepository.save(provider);
        return UserDTO.PaymentProviderSummaryDTO.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO.PaymentProviderSummaryDTO> getActivePaymentProviders(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        return paymentProviderRepository
                .findByUser_UserIdAndStatus(userId, Status.ACTIVE)
                .stream()
                .map(UserDTO.PaymentProviderSummaryDTO::from)
                .toList();
    }

    @Override
    public PaymentProvider findByIdAndUserId(UUID paymentProviderId, UUID userId) {
        return paymentProviderRepository
                .findByIdAndUser_UserIdAndStatus(paymentProviderId, userId, Status.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Active payment provider not found for user"));
    }
}
