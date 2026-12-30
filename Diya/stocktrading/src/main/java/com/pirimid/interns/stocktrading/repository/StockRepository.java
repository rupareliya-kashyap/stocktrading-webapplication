package com.pirimid.interns.stocktrading.repository;

import com.pirimid.interns.stocktrading.model.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StockRepository extends JpaRepository<Stock, UUID> {
    boolean existsByStockSymbol(String stockSymbol);
    Optional<Stock> findByStockSymbol(String stockSymbol);
    List<Stock> findAllByCategoryIgnoreCase(String category);
    boolean existsByCompanyName(String company);
}
