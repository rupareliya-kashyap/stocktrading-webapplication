package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.DTO.user.AddFundsResponseDTO;
import com.pirimid.interns.stocktrading.DTO.user.CreateUserRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.CreateUserResponseDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserAddFundsRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserDTO;
import com.pirimid.interns.stocktrading.exceptions.AlreadyExistsException;
import com.pirimid.interns.stocktrading.exceptions.ResourceNotFoundException;
import com.pirimid.interns.stocktrading.model.Status;
import com.pirimid.interns.stocktrading.model.Transaction;
import com.pirimid.interns.stocktrading.model.User;
import com.pirimid.interns.stocktrading.model.payments.PaymentProvider;
import com.pirimid.interns.stocktrading.repository.UserRepository;
import com.pirimid.interns.stocktrading.service.PaymentProviderService;
import com.pirimid.interns.stocktrading.service.TransactionService;
import com.pirimid.interns.stocktrading.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PaymentProviderService paymentProviderService;
    private final TransactionService transactionService;

    @Override
    @Transactional
    public CreateUserResponseDTO createUser(CreateUserRequestDTO request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new AlreadyExistsException("Username '" + request.username() + "' is already taken");
        }
        User user = CreateUserRequestDTO.to(request);
        User savedUser = userRepository.save(user);
        return CreateUserResponseDTO.from(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO findById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return UserDTO.from(user);
    }

    @Override
    @Transactional
    public AddFundsResponseDTO addFunds(UUID userId, UserAddFundsRequestDTO request) {
        User user = getUserById(userId);
        PaymentProvider provider = paymentProviderService.findByIdAndUserId(request.paymentProviderId(), userId);

        if (!provider.pay(request.amount())) {
            throw new IllegalStateException("Payment failed");
        }

        Transaction transaction = new Transaction(user, provider, request.amount());
        user.setFunds(user.getFunds().add(request.amount()));

        Transaction savedTransaction = transactionService.createTransaction(transaction);
        user.addTransaction(savedTransaction);

        return AddFundsResponseDTO.from(user, provider);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO findByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
        return UserDTO.from(user);
    }

    @Override
    public User getUserById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        if (user.getStatus() != Status.ACTIVE) {
            throw new IllegalStateException("User account is not active");
        }
        return user;
    }
}
