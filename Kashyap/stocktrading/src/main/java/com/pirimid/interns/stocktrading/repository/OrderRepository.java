package com.pirimid.interns.stocktrading.repository;

import com.pirimid.interns.stocktrading.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
}
