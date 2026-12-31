package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.DTO.user.CreateUserRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserResponseDTO;
import com.pirimid.interns.stocktrading.model.User;
import com.pirimid.interns.stocktrading.repository.UserRepository;
import com.pirimid.interns.stocktrading.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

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
    public User addFunds(UUID userId, BigDecimal amount) {
        User user = getUserById(userId);
        user.setFunds(user.getFunds().add(amount));
        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO findByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return UserDTO.from(user);
    }

    @Override
    public User getUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
