package com.pirimid.StockTradingApplication.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID userId;

    @NotBlank
    private String userName;

    @NotBlank
    @Email(message = "Enter valid Email")
    @Column(unique = true)
    private String email;

    @NotBlank
    private String password;

    @PositiveOrZero(message = "funds must not be nagative")
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal availableFunds;

    @OneToMany(mappedBy = "user",cascade = CascadeType.ALL,fetch = FetchType.LAZY)
    List<StockOrder> stockOrders=new ArrayList<>();

    @OneToMany(mappedBy = "user",cascade = CascadeType.ALL,fetch = FetchType.LAZY)
    List<StockHolding>  stockHoldings=new ArrayList<>();
}
