package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.DTO.portfolio.HoldingResponseDTO;
import com.pirimid.interns.stocktrading.DTO.portfolio.PortfolioResponseDTO;
import com.pirimid.interns.stocktrading.DTO.user.UpdateFundsRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.CreateUserRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserResponseDTO;
import com.pirimid.interns.stocktrading.exceptions.ResourceAlreadyExistsException;
import com.pirimid.interns.stocktrading.exceptions.ResourceNotFoundException;
import com.pirimid.interns.stocktrading.model.Holding;
import com.pirimid.interns.stocktrading.model.User;
import com.pirimid.interns.stocktrading.repository.UserRepository;
import com.pirimid.interns.stocktrading.service.StockPriceService;
import com.pirimid.interns.stocktrading.service.UserService;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final StockPriceService stockPriceService;

    @Override
    @Transactional
    public UserResponseDTO addUser(CreateUserRequestDTO request)
    {
        if(userRepository.existsByUsername(request.username()))
        {
            throw new ResourceAlreadyExistsException("username already exists");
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
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return UserResponseDTO.from(user);
    }

    @Override
    @Transactional
    public UserResponseDTO addFunds(UpdateFundsRequestDTO requestDTO)
    {
        User user = getUserOrThrow(requestDTO.userId());

        user.setAvailableFunds(user.getAvailableFunds().add(requestDTO.amount()));
        return UserResponseDTO.from(user);
    }


    @Override
    public User getUserOrThrow(UUID userId)
    {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public PortfolioResponseDTO getPortfolio(UUID userId) {
        User user = getUserOrThrow(userId);

        List<HoldingResponseDTO> holdings = user.getAllHoldings()
                .values()
                .stream()
                .map(this::toHoldingResponseDTO)
                .toList();

        BigDecimal totalInvestedAmount = holdings.stream()
                .map(HoldingResponseDTO::investedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCurrentValue = holdings.stream()
                .map(HoldingResponseDTO::currentValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalProfitLoss = totalCurrentValue
                .subtract(totalInvestedAmount);

        BigDecimal totalProfitLossPercentage =
                totalInvestedAmount.signum() == 0
                        ? BigDecimal.ZERO
                        : totalProfitLoss.multiply(BigDecimal.valueOf(100))
                        .divide(totalInvestedAmount, 2, RoundingMode.HALF_UP);

        return new PortfolioResponseDTO(
                user.getUserId(),
                user.getUsername(),
                user.getAvailableFunds(),
                totalInvestedAmount,
                totalCurrentValue,
                totalProfitLoss,
                totalProfitLossPercentage,
                holdings
        );
    }

    private HoldingResponseDTO toHoldingResponseDTO(Holding holding) {

        BigDecimal currentPrice = stockPriceService.getCurrentPrice(
                holding.getStock().getStockSymbol());

        return HoldingResponseDTO.from(holding, currentPrice);
    }
}