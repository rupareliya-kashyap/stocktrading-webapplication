package com.pirimid.stocktradingapp.service.Impl;

import com.pirimid.stocktradingapp.dto.UserCreateDTO;
import com.pirimid.stocktradingapp.dto.UserResponseDTO;
import com.pirimid.stocktradingapp.exception.EmailAlreadyRegisteredException;
import com.pirimid.stocktradingapp.exception.InsufficientBalance;
import com.pirimid.stocktradingapp.exception.UserNotFoundException;
import com.pirimid.stocktradingapp.models.User;
import com.pirimid.stocktradingapp.repository.UserRepository;
import com.pirimid.stocktradingapp.service.UserService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserResponseDTO createUser(UserCreateDTO user) {

        Optional<User> userOptional = userRepository.findByEmail(user.getEmail());
        if (userOptional.isEmpty()) {
            throw new EmailAlreadyRegisteredException(user.getEmail() + " is already exist.");
        }
        User user1 = UserCreateDTO.ToUser(user);
        user1 = userRepository.save(user1);
        return UserResponseDTO.ToUserResponseDTO(user1);
    }

    @Override
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAllUsers();
    }

    @Override
    public UserResponseDTO addBalance(UUID id, BigDecimal balance) {
        if (balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        User user = getById(id);
        user.setBalance(user.getBalance().add(balance));
        user = userRepository.save(user);
        return UserResponseDTO.ToUserResponseDTO(user);

    }

    @Override
    public boolean checkBalance(UUID id, BigDecimal balance) {
        User user = getById(id);
        return  user.getBalance().compareTo(balance) >= 0;
    }

    @Override
    public User getById(UUID id) {
        Optional<User> userOptional = userRepository.findById(id);
        if (userOptional.isEmpty()) {
            throw new UserNotFoundException("User not found with this Id: " + id);
        }
        return userOptional.get();
    }

    @Override
    public UserResponseDTO deductBalance(UUID id, BigDecimal amount) {
        if(amount.compareTo(BigDecimal.ZERO) < 0) {
            throw  new IllegalArgumentException("Amount must be greater than zero");
        }
        if(!checkBalance(id, amount)) {
            throw new InsufficientBalance("Insufficient Balance of Id :" + id);
        }
        User user = getById(id);
        user.setBalance(user.getBalance().subtract(amount));
        user = userRepository.save(user);

        return UserResponseDTO.ToUserResponseDTO(user);
    }


}
