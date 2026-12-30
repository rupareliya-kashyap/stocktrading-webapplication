package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.DTO.payment.AddPaymentProviderRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.CreateUserRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserAddFundsRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserResponseDTO;
import com.pirimid.interns.stocktrading.model.Status;
import com.pirimid.interns.stocktrading.model.User;
import com.pirimid.interns.stocktrading.model.payments.PaymentProvider;
import com.pirimid.interns.stocktrading.repository.PaymentProviderRepository;
import com.pirimid.interns.stocktrading.repository.UserRepository;
import com.pirimid.interns.stocktrading.service.UserService;
import com.pirimid.interns.stocktrading.service.payment.PaymentProviderStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PaymentProviderRepository paymentProviderRepository;
    private final Map<String, PaymentProviderStrategy> paymentStrategies;

    public UserServiceImpl(UserRepository userRepository,
                           PaymentProviderRepository paymentProviderRepository,
                           List<PaymentProviderStrategy> strategyList) {
        this.userRepository = userRepository;
        this.paymentProviderRepository = paymentProviderRepository;
        this.paymentStrategies = strategyList.stream()
                .collect(Collectors.toMap(
                        strategy -> strategy.getType().toUpperCase(Locale.ROOT),
                        strategy -> strategy
                ));
    }

    @Override
    @Transactional
    public UserResponseDTO createUser(CreateUserRequestDTO request) {
        User user = CreateUserRequestDTO.to(request);

        User savedUser = userRepository.save(user);

        return UserResponseDTO.from(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO findById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return UserDTO.from(user);
    }

    @Override
    @Transactional
    public UserResponseDTO addFunds(UUID userId, UserAddFundsRequestDTO request) {
        User user = getUserById(userId);
        user.setFunds(user.getFunds().add(request.amount()));
        return UserResponseDTO.from(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO findByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return UserDTO.from(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    @Transactional
    public UserDTO.PaymentProviderSummaryDTO addPaymentProvider(UUID userId, AddPaymentProviderRequestDTO request) {
        User user = getUserById(userId);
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
    public List<UserDTO.PaymentProviderSummaryDTO> getPaymentProvider(UUID userId) {
        return paymentProviderRepository
                .findByUser_UserIdAndStatus(userId, Status.ACTIVE)
                .stream()
                .map(UserDTO.PaymentProviderSummaryDTO::from)
                .toList();
    }
}
