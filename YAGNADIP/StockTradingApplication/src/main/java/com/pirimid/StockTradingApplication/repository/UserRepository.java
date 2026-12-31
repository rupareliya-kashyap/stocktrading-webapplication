package com.pirimid.StockTradingApplication.repository;

import com.pirimid.StockTradingApplication.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    public boolean existsByemail(String email);
}
