package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.DTO.user.CreateUserRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserResponseDTO;
import com.pirimid.interns.stocktrading.model.User;
import com.pirimid.interns.stocktrading.repository.UserRepository;
import com.pirimid.interns.stocktrading.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    @Transactional
    public UserResponseDTO addUser(CreateUserRequestDTO request)
    {
        if(userRepository.existsByUsername(request.username()))
        {
            throw new IllegalArgumentException("username already exists");
        }

        User savedUser = userRepository.save(CreateUserRequestDTO.to(request));
        return UserResponseDTO.from(savedUser);
    }

    @Override
    public UserResponseDTO findByUserId(UUID userId)
    {
        User user = getUserOrThrow(userId);
        return UserResponseDTO.from(user);
    }

    @Override
    public UserResponseDTO findByUsername(String username)
    {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return UserResponseDTO.from(user);
    }

    @Override
    @Transactional
    public UserResponseDTO addFunds(UUID userId, BigDecimal funds)
    {
        User user = getUserOrThrow(userId);

        user.setAvailableFunds(user.getAvailableFunds().add(funds));
        return UserResponseDTO.from(user);
    }

    @Override
    @Transactional
    public UserResponseDTO deductFunds(UUID userId, BigDecimal funds)
    {
        User user = getUserOrThrow(userId);

        if (user.getAvailableFunds().compareTo(funds) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        user.setAvailableFunds(user.getAvailableFunds().subtract(funds));
        return UserResponseDTO.from(user);
    }

    private User getUserOrThrow(UUID userId)
    {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
