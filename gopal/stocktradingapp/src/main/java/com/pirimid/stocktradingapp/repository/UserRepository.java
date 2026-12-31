package com.pirimid.stocktradingapp.repository;


import com.pirimid.stocktradingapp.dto.UserResponseDTO;
import com.pirimid.stocktradingapp.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    @Query("select new com.pirimid.stocktradingapp.dto.UserResponseDTO(u.id,u.name,u.email,u.balance) from User u")
    List<UserResponseDTO> findAllUsers();

    Optional<User> findByEmail(String email);
}
