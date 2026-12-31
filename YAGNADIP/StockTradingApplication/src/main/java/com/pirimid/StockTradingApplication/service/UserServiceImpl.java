package com.pirimid.StockTradingApplication.service;

import com.pirimid.StockTradingApplication.dto.AddFundsRequest;
import com.pirimid.StockTradingApplication.dto.CreateUserRequest;
import com.pirimid.StockTradingApplication.dto.UserResponce;
import com.pirimid.StockTradingApplication.exception.NotSufficientFundException;
import com.pirimid.StockTradingApplication.exception.UserAlreadyExistException;
import com.pirimid.StockTradingApplication.exception.UserNotFoundException;
import com.pirimid.StockTradingApplication.model.User;
import com.pirimid.StockTradingApplication.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    @Override
    public UserResponce createUser(CreateUserRequest userRequest) {
        if(userRepository.existsByemail(userRequest.getEmail())){
            throw new UserAlreadyExistException("user already exist with this email"+userRequest.getEmail());
        }
        User user = mapToUser(userRequest);
        userRepository.save(user);
        UserResponce userResponce = mapToUserResponse(user);
        return userResponce;
    }

    @Override
    @Transactional
    public BigDecimal increaseFunds(UUID userId,BigDecimal amount) {
        if(amount==null || amount.compareTo(BigDecimal.ZERO)<0){
            throw new IllegalArgumentException("amount must be greater than zero");
        }
        User user = userRepository.findById(userId).orElseThrow(()->
                new UserNotFoundException("user not Found with this id"+userId)
        );

        BigDecimal newAmount = user.getAvailableFunds().add(amount);
        user.setAvailableFunds(newAmount);
        return user.getAvailableFunds();
    }

    @Override
    @Transactional
    public BigDecimal deductFunds(UUID userId, BigDecimal amount) {
        if(amount==null || amount.compareTo(BigDecimal.ZERO)<0){
            throw new IllegalArgumentException("amount must be greater than zero");
        }
        if(!hasSufficientFunds(userId,amount)){
            throw new NotSufficientFundException("User not have enough Funds");
        }
        User user = getUserById(userId);
        BigDecimal newAmount = user.getAvailableFunds().subtract(amount);
        user.setAvailableFunds(newAmount);
        return user.getAvailableFunds();
    }

    @Override
    public boolean hasSufficientFunds(UUID userId, BigDecimal amount) {
        if(amount==null || amount.compareTo(BigDecimal.ZERO)<0){
            throw new IllegalArgumentException("amount must be greater than zero");
        }
        User user = getUserById(userId);
        return user.getAvailableFunds().compareTo(amount) >= 0;

    }

    @Override
    public User getUserById(UUID userId) {
        return userRepository.findById(userId).orElseThrow(()->
                new UserNotFoundException("user not Found with this id"+userId));
    }
    private User mapToUser(CreateUserRequest userRequest) {
        User user = new User();
        user.setUserName(userRequest.getUserName());
        user.setEmail(userRequest.getEmail());
        user.setPassword(userRequest.getPassword());
        user.setAvailableFunds(BigDecimal.ZERO);
        return user;
    }

    private UserResponce mapToUserResponse(User user) {
        UserResponce userResponse = new UserResponce();
        userResponse.setUserId(user.getUserId());
        userResponse.setUsername(user.getUserName());
        userResponse.setEmail(user.getEmail());
        userResponse.setAvailableFund(user.getAvailableFunds());
        return userResponse;
    }


}
