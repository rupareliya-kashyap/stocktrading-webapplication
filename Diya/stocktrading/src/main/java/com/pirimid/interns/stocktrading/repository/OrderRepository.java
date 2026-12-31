package com.pirimid.interns.stocktrading.repository;

import com.pirimid.interns.stocktrading.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {
    List<Order> findAllByUser_UserIdOrderByOrderTimeDesc(UUID userId);
}