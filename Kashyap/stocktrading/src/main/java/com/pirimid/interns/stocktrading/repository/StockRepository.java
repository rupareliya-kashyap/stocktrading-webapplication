package com.pirimid.interns.stocktrading.repository;

import com.pirimid.interns.stocktrading.model.Stock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface StockRepository extends JpaRepository<Stock, UUID> {
    Optional<Stock> findByStockCode(String stockCode);

    boolean existsByStockCode(String stockCode);

    boolean existsByCompany(String company);
}
