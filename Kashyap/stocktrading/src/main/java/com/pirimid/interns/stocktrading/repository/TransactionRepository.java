package com.pirimid.interns.stocktrading.repository;

import com.pirimid.interns.stocktrading.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    List<Transaction> findByUser_UserId(UUID userId);
}
