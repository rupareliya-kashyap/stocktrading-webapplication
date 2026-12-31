package com.pirimid.StockTradingApplication.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class UserResponce {
    private UUID userId;
    private String username;
    private String email;
    private BigDecimal availableFund;
}
