package com.pirimid.StockTradingApplication.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Entity
@Data
public class Stock {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID stockId;

    @NotBlank(message = "stock symbol is required")
    @Column(nullable = false)
    private String symbol;

    @NotBlank(message = "stock company name is required")
    private String companyName;

    @NotBlank(message = "stock category required")
    @Column(nullable = false)
    private String category;

    @OneToMany(fetch = FetchType.LAZY,mappedBy = "stock")
    private List<StockOrder> orders;
}
